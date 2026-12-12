"""Objetos encontrados: HTTP API v2 -> Lambda -> DynamoDB."""
import base64
import datetime as dt
import hashlib
import json
import logging
import os
import time
import uuid
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Attr
from botocore.exceptions import ClientError


log = logging.getLogger(__name__)
log.setLevel(logging.INFO)
ddb = boto3.resource("dynamodb")
objetos = ddb.Table(os.environ["TABLA_OBJETOS"])
fotografias = ddb.Table(os.environ["TABLA_FOTOGRAFIAS"])
usuarios = ddb.Table(os.environ["TABLA_USUARIOS"])
sesiones = ddb.Table(os.environ["TABLA_SESIONES"])
CATEGORIAS = {"Mochilas y bolsos", "Billeteras y documentos", "Electrónica", "Ropa y accesorios", "Llaves", "Otros"}


class ErrorPeticion(Exception):
    def __init__(self, estado, mensaje):
        self.estado, self.mensaje = estado, mensaje


def get_timestamp():
    return dt.datetime.now(dt.timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z")


def build_response(estado, data=None, mensaje=None):
    cuerpo = {"success": estado < 400, "data": data, "timestamp": get_timestamp()}
    if mensaje:
        cuerpo["message"] = mensaje
    def decimal_a_json(valor):
        if isinstance(valor, Decimal):
            return int(valor) if valor % 1 == 0 else float(valor)
        raise TypeError(f"Tipo no serializable: {type(valor).__name__}")
    return {"statusCode": estado, "headers": {"Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store"}, "body": json.dumps(cuerpo, ensure_ascii=False, default=decimal_a_json)}


def exigir(condicion, mensaje, estado=400):
    if not condicion:
        raise ErrorPeticion(estado, mensaje)


def leer_body(event):
    cuerpo = event.get("body") or "{}"
    try:
        if event.get("isBase64Encoded"):
            cuerpo = base64.b64decode(cuerpo, validate=True).decode("utf-8")
        datos = json.loads(cuerpo)
    except (ValueError, TypeError):
        raise ErrorPeticion(400, "JSON inválido")
    exigir(isinstance(datos, dict), "Se requiere un objeto JSON")
    return datos


def autenticar(event):
    headers = {k.lower(): v for k, v in (event.get("headers") or {}).items()}
    autorizacion = headers.get("authorization", "")
    exigir(autorizacion.startswith("Bearer ") and len(autorizacion) > 20, "Inicia sesión", 401)
    hash_token = hashlib.sha256(autorizacion[7:].encode()).hexdigest()
    sesion = sesiones.get_item(Key={"hash_token": hash_token}, ConsistentRead=True).get("Item")
    exigir(sesion and int(sesion["expira_en"]) > int(time.time()), "Sesión vencida", 401)
    usuario = usuarios.get_item(Key={"id_usuario": sesion["id_usuario"]}, ConsistentRead=True).get("Item")
    exigir(usuario and usuario.get("activo") and int(usuario["version_sesion"]) == int(sesion["version_sesion"]), "Sesión vencida", 401)
    return usuario


def texto(datos, nombre, minimo, maximo):
    valor = datos.get(nombre)
    exigir(isinstance(valor, str), f"{nombre} inválido")
    valor = valor.strip()
    exigir(minimo <= len(valor) <= maximo, f"{nombre} debe tener entre {minimo} y {maximo} caracteres")
    return valor


def validar_datos(datos, usuario):
    campos = {"nombre": texto(datos, "nombre", 3, 120), "categoria": texto(datos, "categoria", 1, 120), "descripcion": texto(datos, "descripcion", 10, 1000)}
    exigir(campos["categoria"] in CATEGORIAS, "Categoría inválida")
    otra = datos.get("otra_categoria", "")
    exigir(isinstance(otra, str) and len(otra.strip()) <= 120, "Otra categoría inválida")
    if campos["categoria"] == "Otros":
        exigir(bool(otra.strip()), "Especifica la categoría")
        campos["otra_categoria"] = otra.strip()
    for nombre, maximo in (("lugar_hallazgo", 500), ("comentarios", 1000)):
        valor = datos.get(nombre, "")
        exigir(isinstance(valor, str) and len(valor.strip()) <= maximo, f"{nombre} inválido")
        if valor.strip():
            campos[nombre] = valor.strip()
    fecha = datos.get("fecha_hallazgo")
    if fecha is not None:
        exigir(isinstance(fecha, str), "Fecha de hallazgo inválida")
        try:
            parsed = dt.date.fromisoformat(fecha)
        except ValueError:
            raise ErrorPeticion(400, "Fecha de hallazgo inválida")
        exigir(parsed.isoformat() == fecha and parsed <= dt.datetime.now(dt.timezone(dt.timedelta(hours=-5))).date(), "Fecha de hallazgo futura o inválida")
        campos["fecha_hallazgo"] = fecha
    id_foto = texto(datos, "id_fotografia", 1, 80)
    foto = fotografias.get_item(Key={"id_fotografia": id_foto}, ConsistentRead=True).get("Item")
    exigir(foto and foto.get("id_usuario") == usuario["id_usuario"] and foto.get("completada") and foto.get("uso") == "HALLAZGO", "La fotografía del hallazgo no está disponible")
    campos["id_fotografia"] = id_foto
    return campos


def crear(usuario, datos):
    exigir(usuario["rol"] == "PERSONAL", "Se requiere personal autorizado", 403)
    campos = validar_datos(datos, usuario)
    objeto = {"id_objeto_encontrado": str(uuid.uuid4()), "id_personal_registro": usuario["id_usuario"], **campos, "disponible": True, "creado_en": get_timestamp(), "version": 1}
    objetos.put_item(Item=objeto, ConditionExpression="attribute_not_exists(id_objeto_encontrado)")
    return build_response(201, objeto)


def listar(usuario):
    argumentos = {"ConsistentRead": True}
    if usuario["rol"] != "PERSONAL":
        argumentos["FilterExpression"] = Attr("disponible").eq(True)
    items = []
    while True:
        pagina = objetos.scan(**argumentos)
        items.extend(pagina.get("Items", []))
        if "LastEvaluatedKey" not in pagina:
            break
        argumentos["ExclusiveStartKey"] = pagina["LastEvaluatedKey"]
    items.sort(key=lambda item: item["creado_en"], reverse=True)
    return build_response(200, {"items": items, "nextKey": None})


def buscar(usuario, id_objeto):
    exigir(id_objeto and len(id_objeto) <= 80, "Objeto inválido")
    objeto = objetos.get_item(Key={"id_objeto_encontrado": id_objeto}, ConsistentRead=True).get("Item")
    exigir(objeto, "Objeto no encontrado", 404)
    exigir(usuario["rol"] == "PERSONAL" or objeto.get("disponible"), "Objeto no disponible", 404)
    return build_response(200, objeto)


def lambda_handler(event, context):
    try:
        metodo = event.get("requestContext", {}).get("http", {}).get("method")
        ruta = event.get("rawPath", "").rstrip("/")
        usuario = autenticar(event)
        if ruta == "/objetos-encontrados":
            if metodo == "POST":
                return crear(usuario, leer_body(event))
            if metodo == "GET":
                return listar(usuario)
        if ruta.startswith("/objetos-encontrados/") and metodo == "GET":
            return buscar(usuario, ruta.removeprefix("/objetos-encontrados/"))
        return build_response(404, mensaje="Ruta no encontrada")
    except ErrorPeticion as exc:
        return build_response(exc.estado, mensaje=exc.mensaje)
    except ClientError:
        log.exception("Error AWS en funObjetosEncontrados")
        return build_response(503, mensaje="Servicio temporalmente no disponible")
    except Exception:
        log.exception("Error inesperado en funObjetosEncontrados")
        return build_response(500, mensaje="Error interno")
