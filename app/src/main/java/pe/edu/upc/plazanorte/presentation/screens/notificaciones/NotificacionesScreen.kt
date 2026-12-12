package pe.edu.upc.plazanorte.presentation.screens.notificaciones

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.Notificacion
import pe.edu.upc.plazanorte.presentation.common.Fechas
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

private val azulAvisos = Color(0xFF07599F)
private val tintaAvisos = Color(0xFF17243A)
private val grisAvisos = Color(0xFF647084)

@Composable
fun NotificacionesScreen(state: NotificacionesUiState, vm: NotificacionesViewModel,
    navigate: (String) -> Unit) {
    val notices = state.snapshot.notices.sortedByDescending { it.createdAt }
    val unread = notices.count { !it.read }
    Pagina {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("Avisos y actualizaciones", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = tintaAvisos)
            Text("✓ ${notices.count { it.read }} leídos", style = MaterialTheme.typography.labelMedium,
                color = azulAvisos)
        }
        Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(13.dp)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Surface(Modifier.size(31.dp), color = Color(0xFFDCE9F3), shape = CircleShape) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Info, null, Modifier.size(19.dp), tint = Color(0xFF52738A))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Nota importante", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text("Las posibles coincidencias también pueden consultarse en Mis reportes si las notificaciones del teléfono están desactivadas.",
                        color = grisAvisos, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        notices.forEach { notice ->
            val report = state.snapshot.reports.find { it.id == notice.reportId }
            AvisoCoincidencia(notice, report?.item?.name ?: "tu reporte", state.busy) { vm.read(notice) }
        }
        Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(13.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Surface(Modifier.size(48.dp), color = Color(0xFFDCE7FF), shape = CircleShape) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.NotificationsNone, null, tint = tintaAvisos)
                    }
                }
                Text(if (unread == 0) "Todo al día" else "$unread aviso(s) por revisar",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(if (unread == 0) "No tienes más avisos por el momento. Si se registra un objeto que coincida con tu reporte, lo verás aquí."
                    else "Revisa las posibles coincidencias y confirma los detalles con el personal de Plaza Norte.",
                    style = MaterialTheme.typography.bodySmall, color = grisAvisos)
                TextButton({ navigate(RutasNav.REPORTS) }) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("¿Necesitas ayuda con un reporte?")
                }
            }
        }
    }
}

@Composable
private fun AvisoCoincidencia(notice: Notificacion, reportName: String, busy: Boolean,
    onClick: () -> Unit) {
    val unread = !notice.read
    Card(colors = CardDefaults.cardColors(containerColor = if (unread) Color.White else Color(0xFFF9FAFC)),
        border = BorderStroke(1.dp, if (unread) Color(0xFFDAE7FA) else Color(0xFFE7EAF0)),
        shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            Surface(Modifier.width(4.dp).heightIn(min = 182.dp),
                color = if (unread) azulAvisos else Color(0xFFD8DFE9)) {}
            Column(Modifier.weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Surface(Modifier.size(34.dp), color = Color(0xFFDCE9FF), shape = CircleShape) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Search, null, Modifier.size(19.dp), tint = azulAvisos)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(notice.title, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall, color = tintaAvisos)
                        Text(if (unread) "Sin leer" else "Leído", style = MaterialTheme.typography.labelSmall,
                            color = if (unread) azulAvisos else grisAvisos)
                    }
                    Text(if (unread) "Reciente" else "Leído", style = MaterialTheme.typography.labelSmall,
                        color = azulAvisos)
                }
                Text("Se identificó un objeto que podría coincidir con tu reporte: $reportName (#${notice.reportId.take(8)}).",
                    style = MaterialTheme.typography.bodyMedium, color = grisAvisos)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, null, Modifier.size(16.dp), tint = grisAvisos)
                    Spacer(Modifier.width(4.dp))
                    Text(Fechas.mostrarHora(notice.createdAt), style = MaterialTheme.typography.bodySmall,
                        color = grisAvisos)
                }
                Button(onClick, Modifier.fillMaxWidth(), enabled = !busy,
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE1ECFF),
                        contentColor = azulAvisos)) {
                    Text("Ver detalle de coincidencia", Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(18.dp))
                }
            }
        }
    }
}
