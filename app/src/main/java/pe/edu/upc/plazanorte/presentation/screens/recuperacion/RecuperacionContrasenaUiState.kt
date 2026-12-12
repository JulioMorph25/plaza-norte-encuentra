package pe.edu.upc.plazanorte.presentation.screens.recuperacion
import pe.edu.upc.plazanorte.domain.model.*
data class RecuperacionContrasenaUiState(val busy: Boolean = false, val error: String? = null, val recovery: Recuperacion? = null)
