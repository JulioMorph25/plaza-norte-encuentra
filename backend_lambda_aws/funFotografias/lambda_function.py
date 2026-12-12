"""Fotos privadas: autorización de subida, comprobación en S3 y consulta temporal."""
import base64
import datetime as dt
import hashlib
import json
import logging
import os
import time
import uuid

import boto3
from botocore.config import Config
from botocore.exceptions import ClientError


log = logging.getLogger(__name__)
log.setLevel(logging.INFO)
ddb = boto3.resource("dynamodb")
s3 = boto3.client("s3", config=Config(signature_version="s3v4"))
fotografias = ddb.Table(os.environ["TABLA_FOTOGRAFIAS"])
usuarios = ddb.Table(os.environ["TABLA_USUARIOS"])
sesiones = ddb.Table(os.environ["TABLA_SESIONES"])
BUCKET = os.environ["PHOTO_BUCKET"]
TIPOS = {"image/jpeg": "jpg", "image/png": "png", "image/webp": "webp"}
MAX_BYTES = 8 * 1024 * 1024


class ErrorPeticion(Exception):
    def __init__(self, estado, mensaje):
        self.estado, self.mensaje = estado, mensaje


def get_timestamp():
    return dt.datetime.now(dt.timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z")


def build_response(estado, data=None, mensaje=None):
    cuerpo = {"success": estado < 400, "data": data, "timestamp": get_timestamp()}
    if mensaje:
        cuerpo["message"] = mensaje
    return {"statusCode": estado, "headers": {"Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store"}, "body": json.dumps(cuerpo, ensure_ascii=False)}


def exigir(condicion, mensaje, estado=400):
    if not condicion:
        raise ErrorPeticion(estado, mensaje)


def leer_body(event):
    contenido = event.get("body") or "{}"
    try:
        if event.get("isBase64Encoded"):
            contenido = base64.b64decode(contenido, validate=True).decode("utf-8")
        datos = json.loads(contenido)
    except (ValueError, TypeError):
        raise ErrorPeticion(400, "JSON inválido")
    exigir(isinstance(datos, dict), "Se requiere un objeto JSON")
    return datos


def autenticar(event):
    encabezados = {k.lower(): v for k, v in (event.get("headers") or {}).items()}
    autorizacion = encabezados.get("authorization", "")
    exigir(autorizacion.startswith("Bearer ") and len(autorizacion) > 20, "Inicia sesión", 401)
    token = autorizacion[7:]
    clave = hashlib.sha256(token.encode()).hexdigest()
    sesion = sesiones.get_item(Key={"hash_token": clave}, ConsistentRead=True).get("Item")
    exigir(sesion and int(sesion["expira_en"]) > int(time.time()), "Sesión vencida", 401)
    usuario = usuarios.get_item(Key={"id_usuario": sesion["id_usuario"]}, ConsistentRead=True).get("Item")
    exigir(usuario and usuario.get("activo") and int(usuario["version_sesion"]) == int(sesion["version_sesion"]), "Sesión vencida", 401)
    return usuario


def solicitar(usuario, datos):
    tipo = datos.get("tipo_contenido")
    tamano = datos.get("tamano_bytes")
    uso = datos.get("uso")
    exigir(tipo in TIPOS, "Usa una imagen JPEG, PNG o WebP")
    exigir(type(tamano) is int and 0 < tamano <= MAX_BYTES, "La fotografía debe ocupar entre 1 byte y 8 MB")
    exigir(uso in ("PERDIDA", "HALLAZGO"), "Uso de fotografía inválido")
    exigir(uso != "HALLAZGO" or usuario["rol"] == "PERSONAL", "Se requiere personal autorizado", 403)
    id_fotografia = str(uuid.uuid4())
    clave_s3 = f"fotografias/{id_fotografia}.{TIPOS[tipo]}"
    url = s3.generate_presigned_url("put_object", Params={"Bucket": BUCKET, "Key": clave_s3, "ContentType": tipo}, ExpiresIn=300, HttpMethod="PUT")
    fotografias.put_item(Item={"id_fotografia": id_fotografia, "id_usuario": usuario["id_usuario"], "clave_s3": clave_s3, "tipo_contenido": tipo, "uso": uso, "completada": False, "creado_en": get_timestamp()}, ConditionExpression="attribute_not_exists(id_fotografia)")
    return build_response(201, {"id_fotografia": id_fotografia, "url_subida": url, "tipo_contenido": tipo, "vence_en_segundos": 300})


def foto_propia(usuario, id_fotografia, lectura=False):
    exigir(id_fotografia and len(id_fotografia) <= 80, "Identificador de fotografía inválido")
    foto = fotografias.get_item(Key={"id_fotografia": id_fotografia}, ConsistentRead=True).get("Item")
    exigir(foto, "Fotografía no encontrada", 404)
    permitido = foto["id_usuario"] == usuario["id_usuario"] or usuario["rol"] == "PERSONAL" or (lectura and foto.get("uso") == "HALLAZGO" and foto.get("completada"))
    exigir(permitido, "Acceso denegado", 403)
    return foto


def completar(usuario, datos):
    foto = foto_propia(usuario, datos.get("id_fotografia"))
    exigir(foto["id_usuario"] == usuario["id_usuario"], "Solo quien la subió puede completarla", 403)
    if foto.get("completada"):
        return build_response(200, {"id_fotografia": foto["id_fotografia"], "tamano_bytes": int(foto["tamano_bytes"])})
    try:
        objeto = s3.head_object(Bucket=BUCKET, Key=foto["clave_s3"])
    except ClientError as exc:
        if exc.response["Error"]["Code"] in ("404", "NoSuchKey", "NotFound"):
            raise ErrorPeticion(400, "La fotografía todavía no se ha subido")
        raise
    tamano = int(objeto["ContentLength"])
    tipo = objeto.get("ContentType")
    exigir(0 < tamano <= MAX_BYTES and tipo == foto["tipo_contenido"], "Fotografía inválida")
    fotografias.update_item(Key={"id_fotografia": foto["id_fotografia"]}, UpdateExpression="SET completada = :si, tamano_bytes = :tamano", ConditionExpression="id_usuario = :usuario AND completada = :no", ExpressionAttributeValues={":si": True, ":no": False, ":usuario": usuario["id_usuario"], ":tamano": tamano})
    return build_response(200, {"id_fotografia": foto["id_fotografia"], "tamano_bytes": tamano})


def consultar(usuario, id_fotografia):
    foto = foto_propia(usuario, id_fotografia, lectura=True)
    exigir(foto.get("completada"), "Fotografía aún no disponible", 409)
    # Las fotos de hallazgos completados pueden ser consultadas por visitantes autenticados.
    url = s3.generate_presigned_url("get_object", Params={"Bucket": BUCKET, "Key": foto["clave_s3"]}, ExpiresIn=300)
    return build_response(200, {"id_fotografia": id_fotografia, "url_lectura": url, "vence_en_segundos": 300})


def lambda_handler(event, context):
    try:
        metodo = event.get("requestContext", {}).get("http", {}).get("method")
        ruta = event.get("rawPath", "").rstrip("/")
        usuario = autenticar(event)
        if metodo == "POST" and ruta == "/fotografias/solicitar":
            return solicitar(usuario, leer_body(event))
        if metodo == "POST" and ruta == "/fotografias/completar":
            return completar(usuario, leer_body(event))
        if metodo == "GET" and ruta.startswith("/fotografias/"):
            return consultar(usuario, ruta.removeprefix("/fotografias/"))
        return build_response(404, mensaje="Ruta no encontrada")
    except ErrorPeticion as exc:
        return build_response(exc.estado, mensaje=exc.mensaje)
    except ClientError:
        log.exception("Error AWS en funFotografias")
        return build_response(503, mensaje="Servicio temporalmente no disponible")
    except Exception:
        log.exception("Error inesperado en funFotografias")
        return build_response(500, mensaje="Error interno")
