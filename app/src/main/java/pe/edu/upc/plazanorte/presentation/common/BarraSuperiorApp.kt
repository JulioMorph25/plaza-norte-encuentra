package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun BarraSuperiorApp(title: String, showBack: Boolean, authenticated: Boolean, busy: Boolean,
    onBack: () -> Unit, onRefresh: () -> Unit, onProfile: () -> Unit, onSearch: () -> Unit) {
    TopAppBar(title = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (title in listOf("Recuperar contraseña", "Restablecer contraseña", "Reportar extravío", "Crear cuenta", "Detalle de mi reporte", "Mi Perfil", "Editar cuenta", "Cambiar contraseña")) Image(painterResource(R.drawable.icono_plaza_norte_encuentra), null, Modifier.size(24.dp))
            if (title == "Inicio" || title == "Mis reportes") Column {
                Text("PLAZA NORTE", style = MaterialTheme.typography.labelSmall)
                Text(title, style = MaterialTheme.typography.titleMedium)
            } else Text(title, style = MaterialTheme.typography.titleMedium)
        }
    }, navigationIcon = {
        if (showBack) IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
        else Image(painterResource(R.drawable.icono_plaza_norte_encuentra), null, Modifier.padding(start = 16.dp).size(28.dp))
    }, actions = {
        if (authenticated) {
            if (title == "Inicio" || title == "Mis reportes" || title == "Inicio del personal" || title == "Registrar hallazgo" || title == "Gestión de reportes" || title == "Notificaciones") IconButton(onSearch) { Icon(Icons.Outlined.Search, "Buscar reportes") }
            else if (title !in listOf("Reportar extravío", "Detalle de mi reporte", "Mi Perfil", "Editar cuenta", "Cambiar contraseña")) IconButton(onRefresh, enabled = !busy) { Icon(Icons.Outlined.Refresh, "Actualizar") }
            if (title !in listOf("Mi Perfil", "Editar cuenta", "Cambiar contraseña"))
                IconButton(onProfile) { Icon(Icons.Outlined.AccountCircle, "Mi cuenta") }
        }
    })
}
