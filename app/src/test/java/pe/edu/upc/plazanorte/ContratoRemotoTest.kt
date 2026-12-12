package pe.edu.upc.plazanorte

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assert.*
import org.junit.Test
import pe.edu.upc.plazanorte.data.remote.api.*
import pe.edu.upc.plazanorte.data.remote.dto.*
import pe.edu.upc.plazanorte.data.repository.RepositorioPlazaRemoto
import pe.edu.upc.plazanorte.di.ModuloRed
import pe.edu.upc.plazanorte.domain.model.*
import java.lang.reflect.Proxy
import java.util.concurrent.TimeUnit
import java.net.ServerSocket
import java.util.concurrent.Executors

class ContratoRemotoTest {
    private val gson = Gson()
    private val json = """{
      "reports":[{"id":"PN-1","ownerId":"u1","item":{"name":"Mochila","category":"Mochilas y bolsos","date":"2026-10-24","photo":"s3:foto","photoUrl":"https://example.com/foto"},"status":"IN_PROGRESS","createdAt":"2026-10-24T18:00:00Z"}],
      "found":[{"id":"OBJ-1","item":{"name":"Mochila","category":"Mochilas y bolsos"},"createdAt":"2026-10-25","available":true}],
      "matches":[{"reportId":"PN-1","foundId":"OBJ-1"}],
      "notices":[{"id":"n1","ownerId":"u1","reportId":"PN-1","foundId":"OBJ-1","title":"Posible coincidencia","createdAt":"2026-10-25","read":false}]
    }"""

    @Test fun resumenConvierteEntidadesAnidadasSinCambiarIdentificadores() {
        val resumen = gson.fromJson(json, ResumenDatosDto::class.java).toDomain()
        assertEquals(EstadoReporte.IN_PROGRESS, resumen.reports.single().status)
        assertEquals("2026-10-24", resumen.reports.single().item.date)
        assertEquals("https://example.com/foto", resumen.reports.single().item.photoUrl)
        assertEquals(resumen.found.single().id, resumen.matches.single().foundId)
        assertEquals(resumen.reports.single().id, resumen.notices.single().reportId)
        assertFalse(resumen.notices.single().read)
    }

    @Test fun repositorioUsaDtoEnAmbasDireccionesYLimpiaSesion() = runBlocking {
        val peticiones = mutableMapOf<String, Any?>()
        val api = Proxy.newProxyInstance(ApiPlaza::class.java.classLoader, arrayOf(ApiPlaza::class.java)) { _, method, args ->
            peticiones[method.name] = if (method.name == "cambiarEstado" || method.name == "editarReporte") args?.get(1) else args?.firstOrNull()
            when (method.name) {
                "iniciarSesion" -> RespuestaNube(true, SesionNube(UsuarioNube("u1", "Ana Perez", "12345678", "ana@demo.pe", "999999999", "VISITANTE"), "sesion-prueba", 1796800000))
                "listarReportes" -> RespuestaNube(true, ListaNube(listOf(ReporteNube("PN-1", "u1", "Mochila", "Mochilas y bolsos", "Mochila azul con cierre", "2026-10-24", "Patio", "REGISTRADO", "2026-10-25", 1))))
                "coincidencias" -> RespuestaNube(true, ListaNube(emptyList<ObjetoNube>()))
                "listarNotificaciones" -> RespuestaNube(true, ListaNube(emptyList<NotificacionNube>()))
                "crearReporte" -> {
                    val solicitud = args!![0] as ReporteSolicitudNube
                    RespuestaNube(true, ReporteNube("PN-2", "u1", solicitud.nombre, solicitud.categoria, solicitud.descripcion, solicitud.fecha_perdida, solicitud.lugar_perdida, "REGISTRADO", "2026-10-25", 1))
                }
                "editarReporte" -> {
                    val solicitud = args!![1] as ReporteSolicitudNube
                    RespuestaNube(true, ReporteNube("PN-2", "u1", solicitud.nombre, solicitud.categoria, solicitud.descripcion, solicitud.fecha_perdida, solicitud.lugar_perdida, "REGISTRADO", "2026-10-25", 2))
                }
                "obtenerReporte" -> RespuestaNube(true, ReporteNube("PN-2", "u1", "Mochila", "Mochilas y bolsos", "Mochila azul con cierre", "2026-10-24", "Patio", "EN_PROCESO", "2026-10-25", 2))
                "cambiarEstado" -> RespuestaNube(true, ReporteNube("PN-2", "u1", "Mochila", "Mochilas y bolsos", "Mochila azul con cierre", "2026-10-24", "Patio", "RECUPERADO", "2026-10-25", 3))
                "registrar" -> RespuestaNube(true, UsuarioNube("u2", "Ana Perez", "12345678", "ana@demo.pe", "999999999", "VISITANTE"))
                "solicitarRecuperacion" -> RespuestaNube<Any>(true, null, "Código enviado")
                else -> error("Método no esperado: ${method.name}")
            }
        } as ApiPlaza
        val sesion = SesionRemota()
        val repo = RepositorioPlazaRemoto(api, OkHttpClient(), sesion)
        assertEquals(Rol.VISITOR, repo.login("ana@demo.pe", "clave").role)
        assertEquals("sesion-prueba", sesion.token)
        assertEquals("PN-1", repo.snapshot().reports.single().id)
        val objeto = DatosObjeto(name = "Llaves", category = "Llaves", date = "2026-10-24", place = "Patio", description = "Llaves con llavero azul")
        assertEquals(objeto, repo.saveLost(null, objeto).item)
        assertTrue(peticiones["crearReporte"] is ReporteSolicitudNube)
        repo.saveLost("PN-2", objeto.copy(description = "Llaves con llavero azul y rojo"))
        assertEquals(1, (peticiones["editarReporte"] as ReporteSolicitudNube).version)
        repo.register(RegistroVisitante("Ana", "12345678", "ana@demo.pe", "clave", "999999999"))
        assertTrue(peticiones["registrar"] is RegistroNube)
        repo.updateStatus("PN-2", EstadoReporte.RECOVERED, true, "OBJ-1")
        val cambio = peticiones["cambiarEstado"] as EstadoSolicitudNube
        assertEquals("RECUPERADO", cambio.estado)
        assertEquals(2, cambio.version)
        assertTrue(cambio.verificacion_presencial)
        assertEquals("OBJ-1", cambio.id_objeto_encontrado)
        assertNull(repo.recover("ana@demo.pe").localToken)
        repo.logout()
        assertNull(sesion.token)
    }

    @Test fun clienteDeFotosNoIncluyeInterceptorDeAutenticacion() {
        val red = ModuloRed("https://example.invalid/", SesionRemota().apply { token = "secreto" })
        assertTrue(red.clienteFotos.interceptors.isEmpty())
        assertEquals(TimeUnit.SECONDS.toMillis(20).toInt(), red.clienteFotos.connectTimeoutMillis)
    }

    @Test fun bearerSeEnviaSoloALaApiYSeRetiraAlCerrarSesion() = runBlocking {
        ServerSocket(0).use { server ->
            server.soTimeout = 5000
            val executor = Executors.newSingleThreadExecutor()
            try {
                val recibidos = executor.submit<List<String>> {
                    (1..3).map {
                        server.accept().use { socket ->
                            socket.soTimeout = 5000
                            val reader = socket.getInputStream().bufferedReader()
                            val headers = buildList {
                                while (true) {
                                    val line = reader.readLine() ?: break
                                    if (line.isEmpty()) break
                                    add(line)
                                }
                            }.joinToString("\n")
                            val body = """{"success":true,"data":{"items":[]},"timestamp":"2026-12-09T00:00:00Z"}"""
                            socket.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.toByteArray().size}\r\nConnection: close\r\n\r\n$body".toByteArray())
                            headers
                        }
                    }
                }
                val url = "http://127.0.0.1:${server.localPort}/"
                val sesion = SesionRemota().apply { token = "token-prueba" }
                val red = ModuloRed(url, sesion)
                red.api.listarNotificaciones()
                red.clienteFotos.newCall(okhttp3.Request.Builder().url(url + "foto").build()).execute().close()
                sesion.token = null
                red.api.listarNotificaciones()
                val headers = recibidos.get(5, TimeUnit.SECONDS)
                assertTrue(headers[0].contains("Authorization: Bearer token-prueba", ignoreCase = true))
                assertFalse(headers[1].contains("Authorization", ignoreCase = true))
                assertFalse(headers[2].contains("Authorization", ignoreCase = true))
            } finally { executor.shutdownNow() }
        }
    }

    @Test fun solicitudesConservanExactamenteElJsonDelDominioAnterior() {
        val objeto = DatosObjeto("Mochila", "Otros", "Equipaje", "Azul", "2026-10-24", "Patio", "s3:foto", "Notas")
        val registro = RegistroVisitante("Ana", "12345678", "ana@demo.pe", "clave", "999999999")
        assertEquals(gson.toJsonTree(objeto), gson.toJsonTree(objeto.toDto()))
        assertEquals(gson.toJsonTree(registro), gson.toJsonTree(registro.toDto()))
    }
}
