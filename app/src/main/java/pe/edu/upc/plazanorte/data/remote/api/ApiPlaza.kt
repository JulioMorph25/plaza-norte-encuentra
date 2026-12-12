package pe.edu.upc.plazanorte.data.remote.api

import pe.edu.upc.plazanorte.data.remote.dto.*
import retrofit2.http.*

/** Contrato de la HTTP API v2 desplegada para las tablas plaza_*. */
interface ApiPlaza {
    @POST("usuarios/iniciar-sesion") suspend fun iniciarSesion(@Body datos: InicioSesionNube): RespuestaNube<SesionNube>
    @POST("usuarios") suspend fun registrar(@Body datos: RegistroNube): RespuestaNube<UsuarioNube>
    @PUT("usuarios/perfil") suspend fun actualizarPerfil(@Body datos: PerfilActualizacionNube): RespuestaNube<UsuarioNube>
    @POST("recuperaciones/solicitar") suspend fun solicitarRecuperacion(@Body datos: CorreoNube): RespuestaNube<Any>
    @POST("recuperaciones/confirmar") suspend fun confirmarRecuperacion(@Body datos: RestablecimientoNube): RespuestaNube<Any>

    @GET("reportes-perdida") suspend fun listarReportes(): RespuestaNube<ListaNube<ReporteNube>>
    @GET("reportes-perdida/{id}") suspend fun obtenerReporte(@Path("id") id: String): RespuestaNube<ReporteNube>
    @POST("reportes-perdida") suspend fun crearReporte(@Body datos: ReporteSolicitudNube): RespuestaNube<ReporteNube>
    @PUT("reportes-perdida/{id}") suspend fun editarReporte(@Path("id") id: String, @Body datos: ReporteSolicitudNube): RespuestaNube<ReporteNube>
    @GET("reportes-perdida/{id}/coincidencias") suspend fun coincidencias(@Path("id") id: String): RespuestaNube<ListaNube<ObjetoNube>>
    @PUT("reportes-perdida/{id}/estado") suspend fun cambiarEstado(@Path("id") id: String, @Body datos: EstadoSolicitudNube): RespuestaNube<ReporteNube>

    @GET("objetos-encontrados") suspend fun listarObjetos(): RespuestaNube<ListaNube<ObjetoNube>>
    @GET("objetos-encontrados/{id}") suspend fun obtenerObjeto(@Path("id") id: String): RespuestaNube<ObjetoNube>
    @POST("objetos-encontrados") suspend fun crearObjeto(@Body datos: ObjetoSolicitudNube): RespuestaNube<ObjetoNube>

    @GET("notificaciones") suspend fun listarNotificaciones(): RespuestaNube<ListaNube<NotificacionNube>>
    @PUT("notificaciones/{id}/leer") suspend fun marcarLeida(@Path("id") id: String): RespuestaNube<NotificacionNube>

    @POST("fotografias/solicitar") suspend fun solicitarFoto(@Body datos: SolicitudFotoNube): RespuestaNube<SubidaFotoNube>
    @POST("fotografias/completar") suspend fun completarFoto(@Body datos: CompletarFotoNube): RespuestaNube<Any>
    @GET("fotografias/{id}") suspend fun consultarFoto(@Path("id") id: String): RespuestaNube<FotoLecturaNube>
}
