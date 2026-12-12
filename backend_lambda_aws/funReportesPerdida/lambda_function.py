"""Reportes de pérdida: HTTP API v2 y tablas DynamoDB separadas."""
import base64
import datetime as dt
import hashlib
import json
import logging
import os
import re
import time
import uuid
import unicodedata
from decimal import Decimal
from zoneinfo import ZoneInfo

import boto3
from boto3.dynamodb.types import TypeSerializer
from botocore.exceptions import ClientError
from boto3.dynamodb.conditions import Attr


log = logging.getLogger(__name__)
log.setLevel(logging.INFO)
ddb = boto3.resource("dynamodb")
cliente = boto3.client("dynamodb")
serializador = TypeSerializer()
reportes = ddb.Table(os.environ["TABLA_REPORTES"])
objetos = ddb.Table(os.environ["TABLA_OBJETOS"])
fotografias = ddb.Table(os.environ["TABLA_FOTOGRAFIAS"])
usuarios = ddb.Table(os.environ["TABLA_USUARIOS"])
sesiones = ddb.Table(os.environ["TABLA_SESIONES"])
CATEGORIAS = {"Mochilas y bolsos", "Billeteras y documentos", "Electrónica", "Ropa y accesorios", "Llaves", "Otros"}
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
    return {"statusCode": estado, "headers": {"Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store"}, "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda v: int(v) if isinstance(v, Decimal) and v % 1 == 0 else float(v))}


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
    encabezados = {k.lower(): v for k, v in (event.get("headers") or {}).items()}
    autorizacion = encabezados.get("authorization", "")
    exigir(autorizacion.startswith("Bearer ") and len(autorizacion) > 20, "Inicia sesión", 401)
    clave = hashlib.sha256(autorizacion[7:].encode()).hexdigest()
    sesion = sesiones.get_item(Key={"hash_token": clave}, ConsistentRead=True).get("Item")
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
    campos = {"nombre": texto(datos, "nombre", 3, 120), "categoria": texto(datos, "categoria", 1, 120), "descripcion": texto(datos, "descripcion", 10, 1000), "fecha_perdida": texto(datos, "fecha_perdida", 10, 10), "lugar_perdida": texto(datos, "lugar_perdida", 3, 500)}
    exigir(campos["categoria"] in CATEGORIAS, "Categoría inválida")
    try:
        fecha = dt.date.fromisoformat(campos["fecha_perdida"])
    except ValueError:
        raise ErrorPeticion(400, "Fecha de pérdida inválida")
    exigir(campos["fecha_perdida"] == fecha.isoformat() and fecha <= dt.datetime.now(ZoneInfo("America/Lima")).date(), "Fecha de pérdida futura o inválida")
    otra = datos.get("otra_categoria", "")
    exigir(isinstance(otra, str) and len(otra.strip()) <= 120, "Otra categoría inválida")
    if campos["categoria"] == "Otros":
        exigir(bool(otra.strip()), "Especifica la categoría")
        campos["otra_categoria"] = otra.strip()
    comentarios = datos.get("comentarios", "")
    exigir(isinstance(comentarios, str) and len(comentarios.strip()) <= 1000, "Comentarios inválidos")
    if comentarios.strip():
        campos["comentarios"] = comentarios.strip()
    id_foto = datos.get("id_fotografia")
    if id_foto is not None:
        exigir(isinstance(id_foto, str) and len(id_foto) <= 80, "Fotografía inválida")
        foto = fotografias.get_item(Key={"id_fotografia": id_foto}, ConsistentRead=True).get("Item")
        exigir(foto and foto["id_usuario"] == usuario["id_usuario"] and foto.get("completada") and foto.get("uso") == "PERDIDA", "La fotografía no está disponible")
        campos["id_fotografia"] = id_foto
    return campos


def crear(usuario, datos):
    exigir(usuario["rol"] == "VISITANTE", "Solo visitantes registran pérdidas", 403)
    campos = validar_datos(datos, usuario)
    ahora = get_timestamp()
    reporte = {"id_reporte": str(uuid.uuid4()), "id_usuario": usuario["id_usuario"], **campos, "estado": "REGISTRADO", "creado_en": ahora, "actualizado_en": ahora, "version": 1}
    reportes.put_item(Item=reporte, ConditionExpression="attribute_not_exists(id_reporte)")
    return build_response(201, reporte)


def listar(usuario):
    argumentos = {"ConsistentRead": True}
    if usuario["rol"] != "PERSONAL":
        argumentos["FilterExpression"] = Attr("id_usuario").eq(usuario["id_usuario"])
    elementos = []
    while True:
        pagina = reportes.scan(**argumentos)
        elementos.extend(pagina.get("Items", []))
        if "LastEvaluatedKey" not in pagina:
            break
        argumentos["ExclusiveStartKey"] = pagina["LastEvaluatedKey"]
    elementos.sort(key=lambda x: x["creado_en"], reverse=True)
    return build_response(200, {"items": elementos, "nextKey": None})


def buscar(usuario, id_reporte):
    exigir(id_reporte and len(id_reporte) <= 80, "Reporte inválido")
    reporte = reportes.get_item(Key={"id_reporte": id_reporte}, ConsistentRead=True).get("Item")
    exigir(reporte, "Reporte no encontrado", 404)
    exigir(reporte["id_usuario"] == usuario["id_usuario"] or usuario["rol"] == "PERSONAL", "Acceso denegado", 403)
    return reporte


def palabras(valor):
    normalizado = unicodedata.normalize("NFD", valor.lower())
    sin_tildes = "".join(c for c in normalizado if unicodedata.category(c) != "Mn")
    return {p for p in re.split(r"[^a-z0-9]+", sin_tildes) if len(p) >= 3 and p not in PALABRAS_COMUNES}


def es_coincidencia(reporte, objeto):
    if reporte["categoria"] != objeto["categoria"] or not objeto.get("disponible"):
        return False
    if reporte["categoria"] == "Otros" and not (palabras(reporte.get("otra_categoria", "")) & palabras(objeto.get("otra_categoria", ""))):
        return False
    texto_reporte = palabras(reporte["nombre"] + " " + reporte["descripcion"])
    texto_objeto = palabras(objeto["nombre"] + " " + objeto["descripcion"])
    return len(texto_reporte & texto_objeto) >= 2


def coincidencias(usuario, id_reporte):
    reporte = buscar(usuario, id_reporte)
    if reporte["estado"] in ("RECUPERADO", "NO_RECUPERADO"):
        return build_response(200, {"items": [], "nextKey": None})
    argumentos = {"ConsistentRead": True, "FilterExpression": Attr("categoria").eq(reporte["categoria"]) & Attr("disponible").eq(True)}
    encontrados = []
    while True:
        pagina = objetos.scan(**argumentos)
        encontrados.extend(objeto for objeto in pagina.get("Items", []) if es_coincidencia(reporte, objeto))
        if "LastEvaluatedKey" not in pagina:
            break
        argumentos["ExclusiveStartKey"] = pagina["LastEvaluatedKey"]
    encontrados.sort(key=lambda item: item["creado_en"], reverse=True)
    return build_response(200, {"items": encontrados, "nextKey": None})


def editar(usuario, id_reporte, datos):
    reporte = buscar(usuario, id_reporte)
    exigir(reporte["id_usuario"] == usuario["id_usuario"] and usuario["rol"] == "VISITANTE", "Solo el titular puede editar", 403)
    exigir(reporte["estado"] == "REGISTRADO", "El reporte ya está en revisión", 409)
    exigir(type(datos.get("version")) is int and datos["version"] == int(reporte["version"]), "El reporte cambió. Vuelve a cargarlo", 409)
    campos = validar_datos(datos, usuario)
    nuevo = {k: v for k, v in reporte.items() if k not in {"nombre", "categoria", "otra_categoria", "descripcion", "fecha_perdida", "lugar_perdida", "id_fotografia", "comentarios"}}
    nuevo.update(campos)
    nuevo["actualizado_en"] = get_timestamp()
    nuevo["version"] = int(reporte["version"]) + 1
    try:
        reportes.put_item(Item=nuevo, ConditionExpression="id_usuario = :titular AND #estado = :registrado AND version = :version", ExpressionAttributeNames={"#estado": "estado"}, ExpressionAttributeValues={":titular": usuario["id_usuario"], ":registrado": "REGISTRADO", ":version": int(reporte["version"])})
    except ClientError as exc:
        if exc.response["Error"]["Code"] == "ConditionalCheckFailedException":
            raise ErrorPeticion(409, "El reporte cambió. Vuelve a cargarlo")
        raise
    return build_response(200, nuevo)


def cambiar_estado(usuario, id_reporte, datos):
    exigir(usuario["rol"] == "PERSONAL", "Se requiere personal autorizado", 403)
    reporte = buscar(usuario, id_reporte)
    actual = reporte["estado"]
    exigir(actual in ("REGISTRADO", "EN_PROCESO"), "El caso ya está cerrado", 409)
    version = datos.get("version")
    exigir(type(version) is int and version == int(reporte["version"]), "El reporte cambió. Vuelve a cargarlo", 409)
    destino = datos.get("estado")
    exigir(destino in ("EN_PROCESO", "RECUPERADO", "NO_RECUPERADO"), "Estado inválido")
    exigir(destino != actual, "El reporte ya tiene ese estado", 409)
    exigir(destino != "EN_PROCESO" or actual == "REGISTRADO", "Transición de estado inválida", 409)
    exigir(destino != "RECUPERADO" or actual == "EN_PROCESO", "Primero coloca el reporte en proceso", 409)
    ahora = get_timestamp()
    valores = {":nuevo": destino, ":actual": actual, ":version": version, ":siguiente": version + 1, ":ahora": ahora}
    expresion = "SET #estado = :nuevo, version = :siguiente, actualizado_en = :ahora"
    acciones = []
    if destino == "RECUPERADO":
        exigir(datos.get("verificacion_presencial") is True, "Confirma la verificación y entrega presencial")
        id_objeto = datos.get("id_objeto_encontrado")
        exigir(isinstance(id_objeto, str) and 1 <= len(id_objeto) <= 80, "Selecciona el objeto encontrado")
        objeto = objetos.get_item(Key={"id_objeto_encontrado": id_objeto}, ConsistentRead=True).get("Item")
        exigir(objeto and objeto.get("disponible"), "El objeto no está disponible", 409)
        valores.update({":objeto": id_objeto, ":personal": usuario["id_usuario"]})
        expresion += ", id_objeto_entregado = :objeto, entregado_en = :ahora, id_personal_entrega = :personal"
        version_objeto = int(objeto["version"])
        acciones.append({"Update": {
            "TableName": objetos.name,
            "Key": {"id_objeto_encontrado": serializador.serialize(id_objeto)},
            "UpdateExpression": "SET disponible = :no, id_reporte_entrega = :reporte, version = :siguiente",
            "ConditionExpression": "disponible = :si AND version = :version AND attribute_not_exists(id_reporte_entrega)",
            "ExpressionAttributeValues": {k: serializador.serialize(v) for k, v in {":no": False, ":si": True, ":reporte": id_reporte, ":version": version_objeto, ":siguiente": version_objeto + 1}.items()}
        }})
    acciones.append({"Update": {
        "TableName": reportes.name,
        "Key": {"id_reporte": serializador.serialize(id_reporte)},
        "UpdateExpression": expresion,
        "ConditionExpression": "#estado = :actual AND version = :version",
        "ExpressionAttributeNames": {"#estado": "estado"},
        "ExpressionAttributeValues": {k: serializador.serialize(v) for k, v in valores.items()}
    }})
    try:
        cliente.transact_write_items(TransactItems=acciones)
    except ClientError as exc:
        if exc.response["Error"]["Code"] == "TransactionCanceledException":
            raise ErrorPeticion(409, "El reporte o el objeto cambió. Vuelve a cargarlo")
        raise
    actualizado = reportes.get_item(Key={"id_reporte": id_reporte}, ConsistentRead=True).get("Item")
    return build_response(200, actualizado)


def lambda_handler(event, context):
    try:
        metodo = event.get("requestContext", {}).get("http", {}).get("method")
        ruta = event.get("rawPath", "").rstrip("/")
        usuario = autenticar(event)
        if ruta == "/reportes-perdida":
            if metodo == "POST":
                return crear(usuario, leer_body(event))
            if metodo == "GET":
                return listar(usuario)
        if ruta.startswith("/reportes-perdida/") and ruta.endswith("/coincidencias") and metodo == "GET":
            id_reporte = ruta.removeprefix("/reportes-perdida/").removesuffix("/coincidencias")
            return coincidencias(usuario, id_reporte)
        if ruta.startswith("/reportes-perdida/") and ruta.endswith("/estado") and metodo == "PUT":
            id_reporte = ruta.removeprefix("/reportes-perdida/").removesuffix("/estado")
            return cambiar_estado(usuario, id_reporte, leer_body(event))
        if ruta.startswith("/reportes-perdida/"):
            id_reporte = ruta.removeprefix("/reportes-perdida/")
            if metodo == "GET":
                return build_response(200, buscar(usuario, id_reporte))
            if metodo == "PUT":
                return editar(usuario, id_reporte, leer_body(event))
        return build_response(404, mensaje="Ruta no encontrada")
    except ErrorPeticion as exc:
        return build_response(exc.estado, mensaje=exc.mensaje)
    except ClientError:
        log.exception("Error AWS en funReportesPerdida")
        return build_response(503, mensaje="Servicio temporalmente no disponible")
    except Exception:
        log.exception("Error inesperado en funReportesPerdida")
        return build_response(500, mensaje="Error interno")
