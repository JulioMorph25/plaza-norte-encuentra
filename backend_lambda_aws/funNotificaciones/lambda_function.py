"""Bandeja de avisos de coincidencias para HTTP API v2."""
import datetime as dt
import hashlib
import json
import logging
import os
import re
import time
import unicodedata
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Attr
from botocore.exceptions import ClientError


log = logging.getLogger(__name__)
log.setLevel(logging.INFO)
ddb = boto3.resource("dynamodb")
avisos = ddb.Table(os.environ["TABLA_NOTIFICACIONES"])
reportes = ddb.Table(os.environ["TABLA_REPORTES"])
objetos = ddb.Table(os.environ["TABLA_OBJETOS"])
usuarios = ddb.Table(os.environ["TABLA_USUARIOS"])
sesiones = ddb.Table(os.environ["TABLA_SESIONES"])
PALABRAS_COMUNES = {"para", "como", "esta", "este", "unos", "unas", "tiene", "color", "objeto", "con", "del", "una", "los", "las", "por"}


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


def scan_completo(tabla, filtro):
    argumentos = {"ConsistentRead": True, "FilterExpression": filtro}
    items = []
    while True:
        pagina = tabla.scan(**argumentos)
        items.extend(pagina.get("Items", []))
        if "LastEvaluatedKey" not in pagina:
            return items
        argumentos["ExclusiveStartKey"] = pagina["LastEvaluatedKey"]


def palabras(valor):
    normalizado = unicodedata.normalize("NFD", valor.lower())
    sin_tildes = "".join(c for c in normalizado if unicodedata.category(c) != "Mn")
    return {p for p in re.split(r"[^a-z0-9]+", sin_tildes) if len(p) >= 3 and p not in PALABRAS_COMUNES}


def es_coincidencia(reporte, objeto):
    if reporte["categoria"] != objeto["categoria"] or not objeto.get("disponible"):
        return False
    if reporte["categoria"] == "Otros" and not (palabras(reporte.get("otra_categoria", "")) & palabras(objeto.get("otra_categoria", ""))):
        return False
    return len(palabras(reporte["nombre"] + " " + reporte["descripcion"]) & palabras(objeto["nombre"] + " " + objeto["descripcion"])) >= 2


def sincronizar(usuario):
    propios = scan_completo(reportes, Attr("id_usuario").eq(usuario["id_usuario"]))
    activos = [r for r in propios if r.get("estado") in ("REGISTRADO", "EN_PROCESO")]
    categorias = {r["categoria"] for r in activos}
    if not categorias:
        return
    encontrados = scan_completo(objetos, Attr("disponible").eq(True))
    for reporte in activos:
        for objeto in encontrados:
            if objeto.get("categoria") not in categorias or not es_coincidencia(reporte, objeto):
                continue
            id_aviso = hashlib.sha256((reporte["id_reporte"] + ":" + objeto["id_objeto_encontrado"]).encode()).hexdigest()[:32]
            aviso = {"id_notificacion": id_aviso, "id_usuario": usuario["id_usuario"], "id_reporte": reporte["id_reporte"], "id_objeto_encontrado": objeto["id_objeto_encontrado"], "titulo": "Nueva posible coincidencia", "creado_en": get_timestamp(), "leida": False}
            try:
                avisos.put_item(Item=aviso, ConditionExpression="attribute_not_exists(id_notificacion)")
            except ClientError as exc:
                if exc.response["Error"]["Code"] != "ConditionalCheckFailedException":
                    raise


def listar(usuario):
    exigir(usuario["rol"] == "VISITANTE", "Bandeja disponible para visitantes", 403)
    sincronizar(usuario)
    items = scan_completo(avisos, Attr("id_usuario").eq(usuario["id_usuario"]))
    items.sort(key=lambda item: item["creado_en"], reverse=True)
    return build_response(200, {"items": items, "nextKey": None})


def marcar_leida(usuario, id_aviso):
    exigir(usuario["rol"] == "VISITANTE", "Bandeja disponible para visitantes", 403)
    exigir(id_aviso and len(id_aviso) <= 80, "Aviso inválido")
    aviso = avisos.get_item(Key={"id_notificacion": id_aviso}, ConsistentRead=True).get("Item")
    exigir(aviso and aviso["id_usuario"] == usuario["id_usuario"], "Aviso no encontrado", 404)
    if not aviso["leida"]:
        ahora = get_timestamp()
        try:
            avisos.update_item(Key={"id_notificacion": id_aviso}, UpdateExpression="SET leida = :si, leida_en = :ahora", ConditionExpression="id_usuario = :usuario AND leida = :no", ExpressionAttributeValues={":si": True, ":no": False, ":ahora": ahora, ":usuario": usuario["id_usuario"]})
        except ClientError as exc:
            if exc.response["Error"]["Code"] != "ConditionalCheckFailedException":
                raise
    actualizado = avisos.get_item(Key={"id_notificacion": id_aviso}, ConsistentRead=True).get("Item")
    return build_response(200, actualizado)


def lambda_handler(event, context):
    try:
        metodo = event.get("requestContext", {}).get("http", {}).get("method")
        ruta = event.get("rawPath", "").rstrip("/")
        usuario = autenticar(event)
        if ruta == "/notificaciones" and metodo == "GET":
            return listar(usuario)
        if ruta.startswith("/notificaciones/") and ruta.endswith("/leer") and metodo == "PUT":
            id_aviso = ruta.removeprefix("/notificaciones/").removesuffix("/leer")
            return marcar_leida(usuario, id_aviso)
        return build_response(404, mensaje="Ruta no encontrada")
    except ErrorPeticion as exc:
        return build_response(exc.estado, mensaje=exc.mensaje)
    except ClientError:
        log.exception("Error AWS en funNotificaciones")
        return build_response(503, mensaje="Servicio temporalmente no disponible")
    except Exception:
        log.exception("Error inesperado en funNotificaciones")
        return build_response(500, mensaje="Error interno")
