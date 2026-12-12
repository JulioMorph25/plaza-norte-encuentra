package pe.edu.upc.plazanorte

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.*
import org.junit.Test
import pe.edu.upc.plazanorte.data.remote.dto.*
import pe.edu.upc.plazanorte.domain.model.EstadoReporte
import pe.edu.upc.plazanorte.domain.model.Rol

class ContratoNubeTest {
    private val gson = Gson()

    @Test fun interpretaRespuestasDeUsuariosYReportes() {
        val sesionJson = """{"success":true,"data":{"usuario":{"id_usuario":"u1","nombres_apellidos":"Agente de Prueba","dni":"87654321","correo":"agente@example.com","celular":"987654321","rol":"PERSONAL"},"token_acceso":"solo-prueba","expira_en":1796800000},"timestamp":"2026-12-09T19:19:55.957Z"}"""
        val tipoSesion = object : TypeToken<RespuestaNube<SesionNube>>() {}.type
        val sesion: RespuestaNube<SesionNube> = gson.fromJson(sesionJson, tipoSesion)
        assertEquals(Rol.STAFF, sesion.dato().usuario.dominio().role)

        val reporteJson = """{"success":true,"data":{"id_reporte":"r1","id_usuario":"u1","nombre":"Mochila azul","categoria":"Mochilas y bolsos","descripcion":"Mochila azul con bolsillo frontal","fecha_perdida":"2026-12-09","lugar_perdida":"Patio de comidas","id_fotografia":"f1","estado":"RECUPERADO","creado_en":"2026-12-09T19:10:38.125Z","version":4}}"""
        val tipoReporte = object : TypeToken<RespuestaNube<ReporteNube>>() {}.type
        val reporte: RespuestaNube<ReporteNube> = gson.fromJson(reporteJson, tipoReporte)
        val dominio = reporte.dato().dominio("https://example.com/foto-temporal")
        assertEquals(EstadoReporte.RECOVERED, dominio.status)
        assertEquals(4, dominio.version)
        assertEquals("f1", dominio.item.photo)
        assertEquals("https://example.com/foto-temporal", dominio.item.photoUrl)
    }

    @Test fun solicitudDeReporteOmiteCamposOpcionalesVacios() {
        val solicitud = ReporteSolicitudNube("Mochila", "Mochilas y bolsos", "Mochila azul con cierre", "2026-12-09", "Patio de comidas")
        val json = gson.toJson(solicitud)
        assertFalse(json.contains("id_fotografia"))
        assertFalse(json.contains("otra_categoria"))
        assertTrue(json.contains("\"fecha_perdida\""))
    }
}
