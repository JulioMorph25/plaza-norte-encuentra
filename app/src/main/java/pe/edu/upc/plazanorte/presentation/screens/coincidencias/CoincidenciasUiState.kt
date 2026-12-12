package pe.edu.upc.plazanorte.presentation.screens.coincidencias
import pe.edu.upc.plazanorte.domain.model.*
data class CoincidenciasUiState(val user: Usuario? = null, val snapshot: ResumenDatos = ResumenDatos(), val busy: Boolean = false, val error: String? = null)
