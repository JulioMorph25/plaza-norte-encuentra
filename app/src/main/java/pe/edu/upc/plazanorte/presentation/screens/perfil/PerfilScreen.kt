package pe.edu.upc.plazanorte.presentation.screens.perfil

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.Rol
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

@Composable
fun PerfilScreen(state: PerfilUiState, vm: PerfilViewModel, navigate: (String) -> Unit) {
    val user = state.user ?: return
    val staff = user.role == Rol.STAFF
    Pagina {
        Card(colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(13.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(Modifier.size(58.dp), shape = CircleShape, color = Color(0xFF1769C5)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(user.name.split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.toString() }
                            .joinToString("").uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Column {
                    Text(user.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(color = Color(0xFFDDE9FF), shape = CircleShape) {
                        Text(if (staff) "● Personal autorizado" else "● Visitante",
                            Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall, color = Color(0xFF14599C))
                    }
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text("Datos personales", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)) {
            Column {
                DatoPerfil(Icons.Outlined.Badge, "DNI", user.dni)
                HorizontalDivider()
                DatoPerfil(Icons.Outlined.Email, if (staff) "Correo institucional" else "Correo electrónico", user.email)
                HorizontalDivider()
                DatoPerfil(Icons.Outlined.Phone, "Teléfono", user.phone)
            }
        }
        Spacer(Modifier.height(2.dp))
        Text("Cuenta y seguridad", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(onClick = { navigate(RutasNav.EDIT_PROFILE) },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(34.dp), color = Color(0xFFE7EEFF), shape = RoundedCornerShape(8.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Edit, null, Modifier.size(19.dp), tint = Color(0xFF0759A6)) }
                }
                Spacer(Modifier.width(12.dp))
                Text("Editar cuenta", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Icon(Icons.Outlined.ChevronRight, null)
            }
        }
        Spacer(Modifier.height(2.dp))
        OutlinedButton(vm::logout, Modifier.fillMaxWidth(), enabled = !state.busy,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEA5555))) {
            Icon(Icons.Outlined.Logout, null, Modifier.size(18.dp), tint = Color(0xFFD12828))
            Spacer(Modifier.width(7.dp))
            Text("Cerrar sesión", color = Color(0xFFD12828))
        }
    }
}

@Composable
private fun DatoPerfil(icon: ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, Modifier.size(21.dp), tint = Color(0xFF33465E))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
