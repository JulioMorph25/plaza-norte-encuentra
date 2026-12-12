package pe.edu.upc.plazanorte.presentation.screens.notificaciones
import pe.edu.upc.plazanorte.domain.model.*
data class NotificacionesUiState(val user: Usuario? = null, val snapshot: ResumenDatos = ResumenDatos(), val busy: Boolean = false, val error: String? = null)
