package pe.edu.upc.plazanorte.presentation.screens.perfil
import pe.edu.upc.plazanorte.domain.model.*
data class PerfilUiState(val user: Usuario? = null, val snapshot: ResumenDatos = ResumenDatos(), val busy: Boolean = false, val error: String? = null)
