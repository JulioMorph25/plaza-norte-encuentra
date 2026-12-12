"""Usuarios: HTTP API v2 -> Lambda -> tres tablas DynamoDB."""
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
import uuid

import boto3
from boto3.dynamodb.types import TypeSerializer
from botocore.exceptions import ClientError


log = logging.getLogger(__name__)
log.setLevel(logging.INFO)
dynamodb = boto3.resource("dynamodb")
cliente = boto3.client("dynamodb")
TABLA_USUARIOS = os.environ["TABLA_USUARIOS"]
TABLA_IDENTIFICADORES = os.environ["TABLA_IDENTIFICADORES"]
TABLA_SESIONES = os.environ["TABLA_SESIONES"]
usuarios = dynamodb.Table(TABLA_USUARIOS)
identificadores = dynamodb.Table(TABLA_IDENTIFICADORES)
sesiones = dynamodb.Table(TABLA_SESIONES)
serializador = TypeSerializer()


class ErrorPeticion(Exception):
    def __init__(self, estado, mensaje):
        self.estado = estado
        self.mensaje = mensaje


def get_timestamp():
    return dt.datetime.now(dt.timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z")


def build_response(estado, data=None, mensaje=None):
    cuerpo = {"success": estado < 400, "data": data, "timestamp": get_timestamp()}
    if mensaje:
        cuerpo["message"] = mensaje
    return {
        "statusCode": estado,
        "headers": {
            "Content-Type": "application/json; charset=utf-8",
            "Cache-Control": "no-store",
        },
        "body": json.dumps(cuerpo, ensure_ascii=False),
    }


def exigir(condicion, mensaje, estado=400):
    if not condicion:
        raise ErrorPeticion(estado, mensaje)


def leer_body(event):
    cuerpo = event.get("body") or "{}"
    if event.get("isBase64Encoded"):
        cuerpo = base64.b64decode(cuerpo, validate=True).decode("utf-8")
    try:
        datos = json.loads(cuerpo)
    except (ValueError, TypeError):
        raise ErrorPeticion(400, "JSON inválido")
    exigir(isinstance(datos, dict), "El cuerpo debe ser un objeto JSON")
    return datos


def correo_normalizado(valor):
    exigir(isinstance(valor, str), "Correo inválido")
    correo = valor.strip().lower()
    exigir(
        len(correo) <= 254 and re.fullmatch(r"[^\s@]+@[^\s@]+\.[^\s@]+", correo),
        "Correo inválido",
    )
    return correo


def clave_segura(valor):
    exigir(
        isinstance(valor, str)
        and 8 <= len(valor) <= 256
        and re.search(r"[A-Za-z]", valor)
        and re.search(r"[0-9]", valor),
        "La contraseña debe tener 8 caracteres, letras y números",
    )


def derivar(clave, sal, iteraciones=120000):
    return hashlib.pbkdf2_hmac(
        "sha256", clave.encode("utf-8"), bytes.fromhex(sal), iteraciones
    ).hex()


def codificar(elemento):
    return {clave: serializador.serialize(valor) for clave, valor in elemento.items()}


def usuario_publico(usuario):
    return {
        campo: usuario[campo]
        for campo in (
            "id_usuario",
            "nombres_apellidos",
            "dni",
            "correo",
            "celular",
            "rol",
            "activo",
            "creado_en",
        )
    }


def registrar(datos):
    nombre = str(datos.get("nombres_apellidos", "")).strip()
    dni = str(datos.get("dni", ""))
    celular = str(datos.get("celular", "")).replace(" ", "")
    correo = correo_normalizado(datos.get("correo", ""))
    clave = datos.get("contrasena")

    exigir(
        2 <= len(nombre.split()) and len(nombre) <= 120,
        "Ingresa nombres y apellidos",
    )
    exigir(re.fullmatch(r"[0-9]{8}", dni), "DNI inválido")
    exigir(re.fullmatch(r"(?:\+51)?9[0-9]{8}", celular), "Celular inválido")
    clave_segura(clave)

    id_usuario = str(uuid.uuid4())
    sal = secrets.token_hex(16)
    usuario = {
        "id_usuario": id_usuario,
        "nombres_apellidos": nombre,
        "dni": dni,
        "correo": correo,
        "celular": celular,
        "rol": "VISITANTE",
        "activo": True,
        "hash_contrasena": derivar(clave, sal),
        "sal": sal,
        "algoritmo": "PBKDF2-HMAC-SHA256",
        "iteraciones": 120000,
        "version_sesion": 0,
        "creado_en": get_timestamp(),
    }
    acciones = [
        {
            "Put": {
                "TableName": TABLA_USUARIOS,
                "Item": codificar(usuario),
                "ConditionExpression": "attribute_not_exists(id_usuario)",
            }
        },
        {
            "Put": {
                "TableName": TABLA_IDENTIFICADORES,
                "Item": codificar(
                    {"identificador": "CORREO#" + correo, "id_usuario": id_usuario}
                ),
                "ConditionExpression": "attribute_not_exists(identificador)",
            }
        },
        {
            "Put": {
                "TableName": TABLA_IDENTIFICADORES,
                "Item": codificar(
                    {"identificador": "DNI#" + dni, "id_usuario": id_usuario}
                ),
                "ConditionExpression": "attribute_not_exists(identificador)",
            }
        },
    ]
    try:
        cliente.transact_write_items(TransactItems=acciones)
    except ClientError as exc:
        if exc.response["Error"]["Code"] == "TransactionCanceledException":
            raise ErrorPeticion(409, "Correo o DNI ya registrado")
        raise
    return build_response(201, usuario_publico(usuario))


def iniciar_sesion(datos):
    correo = correo_normalizado(datos.get("correo", ""))
    clave = datos.get("contrasena", "")
    exigir(
        isinstance(clave, str) and len(clave) <= 256,
        "Correo o contraseña incorrectas",
        401,
    )

    reserva = identificadores.get_item(
        Key={"identificador": "CORREO#" + correo}, ConsistentRead=True
    ).get("Item")
    usuario = (
        usuarios.get_item(
            Key={"id_usuario": reserva["id_usuario"]}, ConsistentRead=True
        ).get("Item")
        if reserva
        else None
    )

    sal = usuario.get("sal") if usuario else None
    calculado = derivar(
        clave,
        sal or "00" * 16,
        int(usuario.get("iteraciones", 120000)) if usuario else 120000,
    )
    correcto = bool(
        usuario
        and usuario.get("activo")
        and usuario.get("algoritmo") == "PBKDF2-HMAC-SHA256"
        and usuario.get("hash_contrasena")
        and hmac.compare_digest(calculado, usuario["hash_contrasena"])
    )
    exigir(correcto, "Correo o contraseña incorrectas", 401)

    token = secrets.token_urlsafe(32)
    ahora = int(time.time())
    sesion = {
        "hash_token": hashlib.sha256(token.encode()).hexdigest(),
        "id_usuario": usuario["id_usuario"],
        "version_sesion": int(usuario["version_sesion"]),
        "creado_en": get_timestamp(),
        "expira_en": ahora + 3600,
    }
    sesiones.put_item(
        Item=sesion, ConditionExpression="attribute_not_exists(hash_token)"
    )
    return build_response(
        200,
        {
            "usuario": usuario_publico(usuario),
            "token_acceso": token,
            "expira_en": sesion["expira_en"],
        },
    )


def autenticar(event):
    encabezados = {
        clave.lower(): valor for clave, valor in (event.get("headers") or {}).items()
    }
    autorizacion = encabezados.get("authorization", "")
    exigir(
        autorizacion.startswith("Bearer ") and len(autorizacion) > 20,
        "Inicia sesión",
        401,
    )

    hash_token = hashlib.sha256(autorizacion[7:].encode()).hexdigest()
    sesion = sesiones.get_item(
        Key={"hash_token": hash_token}, ConsistentRead=True
    ).get("Item")
    exigir(
        sesion and int(sesion["expira_en"]) > int(time.time()),
        "Sesión vencida",
        401,
    )

    usuario = usuarios.get_item(
        Key={"id_usuario": sesion["id_usuario"]}, ConsistentRead=True
    ).get("Item")
    exigir(
        usuario
        and usuario.get("activo")
        and int(usuario["version_sesion"]) == int(sesion["version_sesion"]),
        "Sesión vencida",
        401,
    )
    return usuario


def actualizar_perfil(event, datos):
    usuario = autenticar(event)
    nombre = datos.get("nombres_apellidos")
    celular = datos.get("celular")

    exigir(
        isinstance(nombre, str)
        and 2 <= len(nombre.strip().split())
        and len(nombre.strip()) <= 120,
        "Ingresa nombres y apellidos válidos",
    )
    exigir(
        isinstance(celular, str)
        and re.fullmatch(r"(?:\+51)?9[0-9]{8}", celular.replace(" ", "")),
        "Celular inválido",
    )

    try:
        actualizado = usuarios.update_item(
            Key={"id_usuario": usuario["id_usuario"]},
            UpdateExpression="SET nombres_apellidos = :nombre, celular = :celular",
            ConditionExpression=(
                "attribute_exists(id_usuario) AND activo = :activo "
                "AND version_sesion = :version"
            ),
            ExpressionAttributeValues={
                ":nombre": " ".join(nombre.split()),
                ":celular": celular.replace(" ", ""),
                ":activo": True,
                ":version": usuario["version_sesion"],
            },
            ReturnValues="ALL_NEW",
        )["Attributes"]
    except ClientError as exc:
        if exc.response["Error"]["Code"] == "ConditionalCheckFailedException":
            raise ErrorPeticion(409, "El perfil cambió. Vuelve a iniciar sesión")
        raise

    return build_response(200, usuario_publico(actualizado))


def lambda_handler(event, context):
    try:
        http = event.get("requestContext", {}).get("http", {})
        metodo = http.get("method")
        ruta = event.get("rawPath", "").rstrip("/")

        if metodo == "POST" and ruta == "/usuarios":
            return registrar(leer_body(event))
        if metodo == "POST" and ruta == "/usuarios/iniciar-sesion":
            return iniciar_sesion(leer_body(event))
        if metodo == "PUT" and ruta == "/usuarios/perfil":
            return actualizar_perfil(event, leer_body(event))

        return build_response(404, mensaje="Ruta no encontrada")
    except ErrorPeticion as exc:
        return build_response(exc.estado, mensaje=exc.mensaje)
    except ClientError:
        log.exception("Error de AWS en funUsuarios")
        return build_response(503, mensaje="Servicio temporalmente no disponible")
    except Exception:
        log.exception("Error inesperado en funUsuarios")
        return build_response(500, mensaje="Error interno")