package pe.edu.upc.plazanorte.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

data class ElementoNavegacionInferior(val route: String, val label: String, val icon: ImageVector) {
    companion object {
        fun forRole(staff: Boolean): List<ElementoNavegacionInferior> = if (staff) listOf(
            ElementoNavegacionInferior(RutasNav.HOME, "Inicio", Icons.Outlined.Home),
            ElementoNavegacionInferior(RutasNav.REPORTS, "Reportes", Icons.Outlined.FolderOpen),
            ElementoNavegacionInferior(RutasNav.NEW_FOUND, "Registrar hallazgo", Icons.Outlined.AddCircleOutline)
        ) else listOf(
            ElementoNavegacionInferior(RutasNav.HOME, "Inicio", Icons.Outlined.Home),
            ElementoNavegacionInferior(RutasNav.REPORTS, "Mis reportes", Icons.Outlined.FolderOpen),
            ElementoNavegacionInferior(RutasNav.NOTICES, "Notificaciones", Icons.Outlined.Notifications)
        )
    }
}
