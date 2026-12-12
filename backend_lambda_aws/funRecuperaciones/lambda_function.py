"""Recuperación de contraseña: HTTP API v2, DynamoDB y Brevo."""
import base64
import datetime as dt
import hashlib
import hmac
import json
import logging
import os
import re
import secrets
import time
from urllib.request import Request, urlopen
from urllib.error import HTTPError, URLError

import boto3
from boto3.dynamodb.types import TypeSerializer
from botocore.exceptions import ClientError

log = logging.getLogger(__name__)
log.setLevel(logging.INFO)
ddb = boto3.resource("dynamodb")
cliente = boto3.client("dynamodb")
usuarios = ddb.Table(os.environ["TABLA_USUARIOS"])
identificadores = ddb.Table(os.environ["TABLA_IDENTIFICADORES"])
recuperaciones = ddb.Table(os.environ["TABLA_RECUPERACIONES"])
serializador = TypeSerializer()


class ErrorPeticion(Exception):
    def __init__(self, estado, mensaje):
        self.estado, self.mensaje = estado, mensaje


def get_timestamp():
    return dt.datetime.now(dt.timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z")


def build_response(estado, mensaje):
    cuerpo = {"success": estado < 400, "data": None, "message": mensaje, "timestamp": get_timestamp()}
    return {"statusCode": estado, "headers": {"Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store"}, "body": json.dumps(cuerpo, ensure_ascii=False)}


def leer_body(event):
    cuerpo = event.get("body") or "{}"
    try:
        if event.get("isBase64Encoded"):
            cuerpo = base64.b64decode(cuerpo, validate=True).decode("utf-8")
        datos = json.loads(cuerpo)
    except (ValueError, TypeError):
        raise ErrorPeticion(400, "JSON inválido")
    if not isinstance(datos, dict):
        raise ErrorPeticion(400, "El cuerpo debe ser un objeto JSON")
    return datos


def clave_recuperacion(id_usuario):
    return hashlib.sha256(("CODIGO#" + id_usuario).encode()).hexdigest()


def hash_codigo(sal, codigo):
    return hashlib.sha256((sal + ":" + codigo).encode()).hexdigest()


def enviar_correo(destino, codigo):
    remitente = os.environ["CORREO_REMITENTE"]
    clave = os.environ["BREVO_API_KEY"]
    mensaje = {
        "sender": {"name": "Plaza Norte Encuentra", "email": remitente},
        "to": [{"email": destino}],
        "subject": "Recupera tu cuenta Plaza Norte Encuentra",
        "textContent": "Tu código para restablecer la contraseña de Plaza Norte Encuentra es: " + codigo + "\nIngresa los seis dígitos en la aplicación. Vence en 15 minutos y solo funciona una vez.\nSi no lo solicitaste, ignora este mensaje."
    }
    solicitud = Request("https://api.brevo.com/v3/smtp/email", data=json.dumps(mensaje).encode("utf-8"), headers={"api-key": clave, "Content-Type": "application/json", "Accept": "application/json"}, method="POST")
    with urlopen(solicitud, timeout=10) as respuesta:
        if respuesta.status != 201:
            raise RuntimeError("Brevo no aceptó el envío")


def solicitar(datos):
    correo = datos.get("correo")
    if not isinstance(correo, str) or len(correo) > 254 or not re.fullmatch(r"[^\s@]+@[^\s@]+\.[^\s@]+", correo.strip()):
        raise ErrorPeticion(400, "Correo inválido")
    correo = correo.strip().lower()
    mensaje = "Código enviado. Revisa tu correo e ingrésalo en la aplicación."
    reserva = identificadores.get_item(Key={"identificador": "CORREO#" + correo}, ConsistentRead=True).get("Item")
    usuario = usuarios.get_item(Key={"id_usuario": reserva["id_usuario"]}, ConsistentRead=True).get("Item") if reserva else None
    if not usuario or not usuario.get("activo") or not usuario.get("hash_contrasena"):
        raise ErrorPeticion(404, "Este correo no está registrado")
    if usuario and usuario.get("activo") and usuario.get("hash_contrasena"):
        ahora = int(time.time())
        clave = clave_recuperacion(usuario["id_usuario"])
        anterior = recuperaciones.get_item(Key={"hash_token": clave}, ConsistentRead=True).get("Item")
        if anterior and int(anterior.get("solicitado_en", 0)) + 60 > ahora:
            return build_response(200, "Ya solicitaste un código. Revisa tu correo o espera un minuto para pedir otro.")
        codigo = f"{secrets.randbelow(1_000_000):06d}"
        sal = secrets.token_hex(16)
        nuevo = {"hash_token": clave, "id_usuario": usuario["id_usuario"], "version_sesion": int(usuario["version_sesion"]), "hash_codigo": hash_codigo(sal, codigo), "sal_codigo": sal, "intentos": 0, "solicitado_en": ahora, "creado_en": get_timestamp(), "expira_en": ahora + 900}
        try:
            recuperaciones.put_item(Item=nuevo, ConditionExpression="attribute_not_exists(hash_token) OR solicitado_en <= :limite", ExpressionAttributeValues={":limite": ahora - 60})
        except ClientError as exc:
            if exc.response["Error"]["Code"] == "ConditionalCheckFailedException":
                return build_response(200, "Ya solicitaste un código. Revisa tu correo o espera un minuto para pedir otro.")
            raise
        try:
            enviar_correo(correo, codigo)
        except (HTTPError, URLError, RuntimeError, TimeoutError):
            log.exception("Brevo no pudo enviar la recuperación")
            recuperaciones.delete_item(Key={"hash_token": clave}, ConditionExpression="hash_codigo = :hash", ExpressionAttributeValues={":hash": nuevo["hash_codigo"]})
            raise ErrorPeticion(503, "No se pudo enviar el correo. Inténtalo más tarde")
    return build_response(200, mensaje)


def confirmar(datos):
    correo = datos.get("correo", "")
    codigo = datos.get("codigo", "")
    clave_nueva = datos.get("contrasena", "")
    if not isinstance(correo, str) or not re.fullmatch(r"[^\s@]+@[^\s@]+\.[^\s@]+", correo.strip()) or not isinstance(codigo, str) or not re.fullmatch(r"[0-9]{6}", codigo):
        raise ErrorPeticion(400, "Código inválido")
    correo = correo.strip().lower()
    if not isinstance(clave_nueva, str) or not (8 <= len(clave_nueva) <= 256) or not re.search(r"[A-Za-z]", clave_nueva) or not re.search(r"[0-9]", clave_nueva):
        raise ErrorPeticion(400, "La contraseña debe tener 8 caracteres, letras y números")
    reserva = identificadores.get_item(Key={"identificador": "CORREO#" + correo}, ConsistentRead=True).get("Item")
    if not reserva:
        raise ErrorPeticion(400, "Código inválido o vencido")
    clave = clave_recuperacion(reserva["id_usuario"])
    registro = recuperaciones.get_item(Key={"hash_token": clave}, ConsistentRead=True).get("Item")
    ahora = int(time.time())
    if not registro or int(registro["expira_en"]) <= ahora or int(registro.get("intentos", 5)) >= 5:
        raise ErrorPeticion(400, "Código inválido o vencido")
    calculado = hash_codigo(registro["sal_codigo"], codigo)
    if not hmac.compare_digest(calculado, registro["hash_codigo"]):
        try:
            recuperaciones.update_item(Key={"hash_token": clave}, UpdateExpression="ADD intentos :uno", ConditionExpression="attribute_exists(hash_token) AND intentos < :maximo AND expira_en > :ahora", ExpressionAttributeValues={":uno": 1, ":maximo": 5, ":ahora": ahora})
        except ClientError as exc:
            if exc.response["Error"]["Code"] != "ConditionalCheckFailedException":
                raise
        raise ErrorPeticion(400, "Código incorrecto o vencido")
    sal = secrets.token_hex(16)
    iteraciones = 120000
    derivado = hashlib.pbkdf2_hmac("sha256", clave_nueva.encode(), bytes.fromhex(sal), iteraciones).hex()
    valores_usuario = {":version_anterior": int(registro["version_sesion"]), ":version_nueva": int(registro["version_sesion"]) + 1, ":hash": derivado, ":sal": sal, ":algoritmo": "PBKDF2-HMAC-SHA256", ":iteraciones": iteraciones}
    try:
        cliente.transact_write_items(TransactItems=[
            {"Delete": {"TableName": os.environ["TABLA_RECUPERACIONES"], "Key": {"hash_token": {"S": clave}}, "ConditionExpression": "hash_codigo = :codigo AND intentos < :maximo AND expira_en > :ahora", "ExpressionAttributeValues": {":codigo": {"S": calculado}, ":maximo": {"N": "5"}, ":ahora": {"N": str(ahora)}}}},
            {"Update": {"TableName": os.environ["TABLA_USUARIOS"], "Key": {"id_usuario": {"S": registro["id_usuario"]}}, "UpdateExpression": "SET hash_contrasena = :hash, sal = :sal, algoritmo = :algoritmo, iteraciones = :iteraciones, version_sesion = :version_nueva", "ConditionExpression": "attribute_exists(id_usuario) AND version_sesion = :version_anterior", "ExpressionAttributeValues": {k: serializador.serialize(v) for k, v in valores_usuario.items()}}}
        ])
    except ClientError as exc:
        if exc.response["Error"]["Code"] == "TransactionCanceledException":
            raise ErrorPeticion(400, "Código inválido o ya utilizado")
        raise
    return build_response(200, "Contraseña actualizada. Inicia sesión nuevamente.")


def lambda_handler(event, context):
    try:
        metodo = event.get("requestContext", {}).get("http", {}).get("method")
        ruta = event.get("rawPath", "").rstrip("/")
        if metodo == "POST" and ruta == "/recuperaciones/solicitar":
            return solicitar(leer_body(event))
        if metodo == "POST" and ruta == "/recuperaciones/confirmar":
            return confirmar(leer_body(event))
        return build_response(404, "Ruta no encontrada")
    except ErrorPeticion as exc:
        return build_response(exc.estado, exc.mensaje)
    except ClientError:
        log.exception("Error de AWS en funRecuperaciones")
        return build_response(503, "Servicio temporalmente no disponible")
    except Exception:
        log.exception("Error inesperado en funRecuperaciones")
        return build_response(500, "Error interno")
