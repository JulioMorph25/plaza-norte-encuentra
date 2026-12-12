package pe.edu.upc.plazanorte.presentation.screens.reportes

import androidx.compose.runtime.Composable
import pe.edu.upc.plazanorte.domain.model.Rol
import pe.edu.upc.plazanorte.presentation.common.EstadoVacio
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import androidx.compose.material3.Button
import androidx.compose.material3.Text

@Composable
fun DetalleReporteScreen(id: String, state: DetalleReporteUiState, vm: DetalleReporteViewModel,
    navigate: (String) -> Unit) {
    val report = state.snapshot.reports.find { it.id == id }
    if (report == null) {
        Pagina {
            EstadoVacio("Reporte no disponible", "Actualiza la lista o vuelve a los reportes.")
            Button({ navigate(RutasNav.REPORTS) }) { Text("Ver reportes") }
        }
        return
    }
    val matches = state.snapshot.matches.filter { it.reportId == id }
    if (state.user?.role == Rol.STAFF) ActualizarReportePersonal(report, matches, state, vm, navigate)
    else DetalleReporteVisitante(report, state.user?.name.orEmpty(), matches.size, navigate)
}
