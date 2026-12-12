package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class RespuestaNube<T>(val success: Boolean, val data: T?, val message: String? = null, val timestamp: String? = null) {
    fun dato(): T = data ?: error(message ?: "El servicio no devolvió datos.")
}
data class ListaNube<T>(val items: List<T> = emptyList(), val nextKey: String? = null)
data class InicioSesionNube(val correo: String, val contrasena: String)
data class CorreoNube(val correo: String)
data class RestablecimientoNube(val correo: String, val codigo: String, val contrasena: String)
data class RegistroNube(val nombres_apellidos: String, val dni: String, val correo: String, val contrasena: String, val celular: String)
data class PerfilActualizacionNube(val nombres_apellidos: String, val celular: String)
data class UsuarioNube(val id_usuario: String, val nombres_apellidos: String, val dni: String, val correo: String, val celular: String, val rol: String) {
    fun dominio() = Usuario(id_usuario, nombres_apellidos, dni, correo, celular, if (rol == "PERSONAL") Rol.STAFF else Rol.VISITOR)
}
data class SesionNube(val usuario: UsuarioNube, val token_acceso: String, val expira_en: Long)

data class ReporteNube(
    val id_reporte: String, val id_usuario: String, val nombre: String, val categoria: String,
    val descripcion: String, val fecha_perdida: String, val lugar_perdida: String,
    val estado: String, val creado_en: String, val version: Int = 1,
    val otra_categoria: String? = null, val id_fotografia: String? = null, val comentarios: String? = null
) {
    fun dominio(urlFoto: String? = null) = Reporte(id_reporte, id_usuario,
        DatosObjeto(nombre, categoria, otra_categoria.orEmpty(), descripcion, fecha_perdida, lugar_perdida,
            id_fotografia.orEmpty(), comentarios.orEmpty(), urlFoto),
        when (estado) { "EN_PROCESO" -> EstadoReporte.IN_PROGRESS; "RECUPERADO" -> EstadoReporte.RECOVERED;
            "NO_RECUPERADO" -> EstadoReporte.NOT_RECOVERED; else -> EstadoReporte.REGISTERED }, creado_en, version)
}
data class ReporteSolicitudNube(
    val nombre: String, val categoria: String, val descripcion: String, val fecha_perdida: String,
    val lugar_perdida: String, val otra_categoria: String? = null, val id_fotografia: String? = null,
    val comentarios: String? = null, val version: Int? = null
)
data class EstadoSolicitudNube(val estado: String, val version: Int, val verificacion_presencial: Boolean = false, val id_objeto_encontrado: String? = null)

data class ObjetoNube(
    val id_objeto_encontrado: String, val nombre: String, val categoria: String, val descripcion: String,
    val id_fotografia: String, val disponible: Boolean, val creado_en: String,
    val otra_categoria: String? = null, val fecha_hallazgo: String? = null,
    val lugar_hallazgo: String? = null, val comentarios: String? = null
) {
    fun dominio(urlFoto: String? = null) = ObjetoEncontrado(id_objeto_encontrado,
        DatosObjeto(nombre, categoria, otra_categoria.orEmpty(), descripcion, fecha_hallazgo.orEmpty(),
            lugar_hallazgo.orEmpty(), id_fotografia, comentarios.orEmpty(), urlFoto), creado_en, disponible)
}
data class ObjetoSolicitudNube(
    val nombre: String, val categoria: String, val descripcion: String, val id_fotografia: String,
    val otra_categoria: String? = null, val fecha_hallazgo: String? = null,
    val lugar_hallazgo: String? = null, val comentarios: String? = null
)
data class NotificacionNube(val id_notificacion: String, val id_usuario: String, val id_reporte: String,
    val id_objeto_encontrado: String, val titulo: String, val creado_en: String, val leida: Boolean) {
    fun dominio() = Notificacion(id_notificacion, id_usuario, id_reporte, id_objeto_encontrado, titulo, creado_en, leida)
}
data class SolicitudFotoNube(val tipo_contenido: String, val tamano_bytes: Long, val uso: String)
data class SubidaFotoNube(val id_fotografia: String, val url_subida: String, val tipo_contenido: String)
data class CompletarFotoNube(val id_fotografia: String)
data class FotoLecturaNube(val id_fotografia: String, val url_lectura: String)
