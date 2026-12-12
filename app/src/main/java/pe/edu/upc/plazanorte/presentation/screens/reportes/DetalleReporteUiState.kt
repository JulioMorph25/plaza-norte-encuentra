package pe.edu.upc.plazanorte.presentation.screens.reportes
import pe.edu.upc.plazanorte.domain.model.*
data class DetalleReporteUiState(val user: Usuario? = null, val snapshot: ResumenDatos = ResumenDatos(), val busy: Boolean = false, val error: String? = null)
