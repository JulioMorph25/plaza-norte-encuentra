package pe.edu.upc.plazanorte.presentation.screens.inicio
import pe.edu.upc.plazanorte.domain.model.*
data class InicioUiState(val user: Usuario? = null, val snapshot: ResumenDatos = ResumenDatos(), val busy: Boolean = false, val error: String? = null)
