package pe.edu.upc.plazanorte
import org.junit.Test
import org.junit.Assert.*
import pe.edu.upc.plazanorte.presentation.common.Fechas
class FechasTest {
 @Test fun fechaEnEspanol() { assertEquals("30 de noviembre de 2026", Fechas.mostrar("2026-11-30")) }
 @Test fun horaEnPeruCambiaDia() { assertEquals("29 de noviembre de 2026, 22:15", Fechas.mostrarHora("2026-11-30T03:15:00Z")) }
 @Test fun fechaOpcional() { assertEquals("No especificada", Fechas.mostrar("")) }
}
