package pe.edu.upc.plazanorte.data.repository

import pe.edu.upc.plazanorte.data.remote.api.ApiPlaza
import pe.edu.upc.plazanorte.data.remote.api.SesionRemota
import pe.edu.upc.plazanorte.data.remote.dto.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.RepositorioPlaza
import pe.edu.upc.plazanorte.domain.validation.ErrorValidacion
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/** Adapta las respuestas success/data/timestamp de las seis funciones Lambda al dominio. */
class RepositorioPlazaRemoto(
    private val api: ApiPlaza,
    private val http: OkHttpClient,
    private val sesion: SesionRemota
) : RepositorioPlaza {
    @Volatile private var usuarioActual: Usuario? = null
    private val versionesReportes = ConcurrentHashMap<String, Int>()

    private suspend fun <T> llamada(bloque: suspend () -> T): T = try {
        bloque()
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val detalle = runCatching {
            JsonParser.parseString(e.response()?.errorBody()?.string()).asJsonObject.get("message")?.asString
        }.getOrNull()
        val mensaje = detalle ?: when (e.code()) {
            401 -> "La sesión venció. Vuelve a iniciar sesión."
            403 -> "No tienes permiso para realizar esta acción."
            404 -> "El registro ya no está disponible."
            409 -> "El registro cambió. Actualiza e inténtalo nuevamente."
            400 -> "Revisa los datos ingresados."
            else -> "El servicio no está disponible. Inténtalo nuevamente."
        }
        throw ErrorValidacion(mensaje)
    } catch (e: IOException) {
        throw ErrorValidacion("No se pudo conectar. Revisa tu conexión e inténtalo nuevamente.")
    }

    override suspend fun login(email: String, password: String): Usuario = llamada {
        val datos = try { api.iniciarSesion(InicioSesionNube(email, password)).dato() }
        catch (e: HttpException) {
            if (e.code() == 401) throw ErrorValidacion("Correo o contraseña incorrectas")
            throw e
        }
        sesion.token = datos.token_acceso
        versionesReportes.clear()
        datos.usuario.dominio().also { usuarioActual = it }
    }

    override suspend fun register(input: RegistroVisitante) = llamada {
        api.registrar(RegistroNube(input.name, input.dni, input.email, input.password, input.phone))
        Unit
    }

    override suspend fun logout() {
        // La sesión del laboratorio vence en el servidor; el cliente descarta su token al salir.
        sesion.token = null
        usuarioActual = null
        versionesReportes.clear()
    }

    override suspend fun recover(email: String): Recuperacion = llamada {
        val respuesta = api.solicitarRecuperacion(CorreoNube(email))
        Recuperacion(respuesta.message ?: "Si el correo está registrado, recibirás un código de seis dígitos.")
    }

    override suspend fun resetPassword(token: String, password: String) = llamada {
        val partes = token.split('|', limit = 2)
        if (partes.size != 2) throw ErrorValidacion("Ingresa tu correo y el código de seis dígitos.")
        api.confirmarRecuperacion(RestablecimientoNube(partes[0], partes[1], password))
        sesion.token = null
        usuarioActual = null
        versionesReportes.clear()
        Unit
    }

    override suspend fun updateProfile(name: String, phone: String): Usuario = llamada {
        api.actualizarPerfil(PerfilActualizacionNube(name, phone)).dato().dominio()
            .also { usuarioActual = it }
    }

    override suspend fun snapshot(): ResumenDatos = llamada {
        val usuario = usuarioActual ?: throw ErrorValidacion("Inicia sesión nuevamente.")
        val reportes = api.listarReportes().dato().items
        reportes.forEach { versionesReportes[it.id_reporte] = it.version }
        val coincidencias = mutableListOf<Coincidencia>()
        val objetosPorId = linkedMapOf<String, ObjetoNube>()
        for (reporte in reportes) {
            if (reporte.estado !in listOf("REGISTRADO", "EN_PROCESO")) continue
            for (objeto in api.coincidencias(reporte.id_reporte).dato().items) {
                coincidencias += Coincidencia(reporte.id_reporte, objeto.id_objeto_encontrado)
                objetosPorId[objeto.id_objeto_encontrado] = objeto
            }
        }
        if (usuario.role == Rol.STAFF) {
            api.listarObjetos().dato().items.forEach { objetosPorId[it.id_objeto_encontrado] = it }
        }
        val avisos = if (usuario.role == Rol.VISITOR) api.listarNotificaciones().dato().items.map { it.dominio() } else emptyList()
        ResumenDatos(
            reportes.map { it.dominio(urlFoto(it.id_fotografia)) },
            objetosPorId.values.map { it.dominio(urlFoto(it.id_fotografia)) },
            coincidencias,
            avisos
        )
    }

    private suspend fun urlFoto(id: String?): String? {
        if (id.isNullOrBlank()) return null
        return try { api.consultarFoto(id).dato().url_lectura }
        catch (e: CancellationException) { throw e }
        catch (_: HttpException) { null }
        catch (_: IOException) { null }
    }

    override suspend fun saveLost(id: String?, draft: DatosObjeto): Reporte = llamada {
        val version = id?.let { versionesReportes[it] ?: throw ErrorValidacion("Actualiza el reporte antes de editarlo.") }
        val solicitud = ReporteSolicitudNube(draft.name, draft.category, draft.description, draft.date,
            draft.place, draft.otherCategory.takeIf { it.isNotBlank() }, draft.photo.takeIf { it.isNotBlank() },
            draft.comments.takeIf { it.isNotBlank() }, version)
        val guardado = if (id == null) api.crearReporte(solicitud).dato() else api.editarReporte(id, solicitud).dato()
        versionesReportes[guardado.id_reporte] = guardado.version
        guardado.dominio(urlFoto(guardado.id_fotografia))
    }

    override suspend fun saveFound(draft: DatosObjeto): ObjetoEncontrado = llamada {
        val solicitud = ObjetoSolicitudNube(draft.name, draft.category, draft.description, draft.photo,
            draft.otherCategory.takeIf { it.isNotBlank() }, draft.date.takeIf { it.isNotBlank() },
            draft.place.takeIf { it.isNotBlank() }, draft.comments.takeIf { it.isNotBlank() })
        val guardado = api.crearObjeto(solicitud).dato()
        guardado.dominio(urlFoto(guardado.id_fotografia))
    }

    override suspend fun updateStatus(id: String, status: EstadoReporte, verified: Boolean, foundId: String?) = llamada {
        val version = versionesReportes[id] ?: throw ErrorValidacion("Actualiza el reporte antes de cambiar su estado.")
        val estado = when (status) {
            EstadoReporte.IN_PROGRESS -> "EN_PROCESO"
            EstadoReporte.RECOVERED -> "RECUPERADO"
            EstadoReporte.NOT_RECOVERED -> "NO_RECUPERADO"
            EstadoReporte.REGISTERED -> "REGISTRADO"
        }
        val actualizado = api.cambiarEstado(id, EstadoSolicitudNube(estado, version, verified, foundId)).dato()
        versionesReportes[id] = actualizado.version
        Unit
    }

    override suspend fun markRead(id: String) = llamada { api.marcarLeida(id); Unit }

    override suspend fun registerDevice(token: String) {
        // La ruta de dispositivos y el envío FCM se incorporarán después de la integración principal.
    }

    override suspend fun uploadPhoto(source: String, found: Boolean): String = llamada {
        if (source.matches(Regex("[0-9a-fA-F-]{36}"))) return@llamada source
        val archivo = File(source.removePrefix("file://"))
        if (!archivo.isFile || archivo.length() <= 0 || archivo.length() > 8L * 1024 * 1024)
            throw ErrorValidacion("Selecciona una imagen válida de hasta 8 MB.")
        // SelectorFotografia normaliza las imágenes de cámara y galería a JPEG.
        val ticket = api.solicitarFoto(SolicitudFotoNube("image/jpeg", archivo.length(), if (found) "HALLAZGO" else "PERDIDA")).dato()
        if (!ticket.url_subida.startsWith("https://")) throw ErrorValidacion("El servicio devolvió una URL de subida inválida.")
        http.newCall(Request.Builder().url(ticket.url_subida)
            .put(archivo.asRequestBody("image/jpeg".toMediaType())).build()).execute().use { respuesta ->
            if (!respuesta.isSuccessful) throw IOException("No se pudo subir la fotografía")
        }
        api.completarFoto(CompletarFotoNube(ticket.id_fotografia))
        ticket.id_fotografia
    }
}
