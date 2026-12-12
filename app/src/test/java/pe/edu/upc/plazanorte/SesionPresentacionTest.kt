package pe.edu.upc.plazanorte

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.RepositorioPlaza
import pe.edu.upc.plazanorte.domain.usecase.CargarReportes
import pe.edu.upc.plazanorte.domain.validation.ErrorValidacion
import pe.edu.upc.plazanorte.presentation.common.SesionPresentacion
import java.lang.reflect.Proxy

class SesionPresentacionTest {
    private val usuario = Usuario("u1", "Ana", "12345678", "ana@demo.pe", "999999999", Rol.VISITOR)
    private fun repositorio(datos: () -> ResumenDatos) = Proxy.newProxyInstance(
        RepositorioPlaza::class.java.classLoader, arrayOf(RepositorioPlaza::class.java)
    ) { _, method, _ ->
        check(method.name == "snapshot")
        datos()
    } as RepositorioPlaza

    @Test fun cambiosSeCompartenYSalirBorraLosDatosDelUsuario() = runBlocking {
        var respuesta = ResumenDatos()
        val sesion = SesionPresentacion(CargarReportes(repositorio { respuesta }))
        sesion.iniciar(usuario)
        respuesta = ResumenDatos(reports = listOf(Reporte("PN-1", "u1", DatosObjeto(name = "Llaves"), EstadoReporte.REGISTERED, "2026-10-24")))
        sesion.actualizar()
        assertEquals("PN-1", sesion.state.value.snapshot.reports.single().id)
        assertEquals(usuario, sesion.state.value.user)
        sesion.cerrar()
        assertNull(sesion.state.value.user)
        assertTrue(sesion.state.value.snapshot.reports.isEmpty())
        sesion.actualizar()
        assertTrue(sesion.state.value.snapshot.reports.isEmpty())
    }

    @Test fun falloDeCargaNoPublicaUnaSesionParcial() = runBlocking {
        val sesion = SesionPresentacion(CargarReportes(repositorio { throw ErrorValidacion("sin red") }))
        try {
            sesion.iniciar(usuario)
            fail("Debió fallar la carga")
        } catch (_: ErrorValidacion) { }
        assertNull(sesion.state.value.user)
        assertTrue(sesion.state.value.snapshot.reports.isEmpty())
    }
}
