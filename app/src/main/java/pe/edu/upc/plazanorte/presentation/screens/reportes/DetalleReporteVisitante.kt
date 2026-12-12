package pe.edu.upc.plazanorte.presentation.screens.reportes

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
import pe.edu.upc.plazanorte.domain.model.EstadoReporte
import pe.edu.upc.plazanorte.domain.model.Reporte
import pe.edu.upc.plazanorte.presentation.common.Fechas
import pe.edu.upc.plazanorte.presentation.common.Fotografia
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import pe.edu.upc.plazanorte.ui.theme.Blue

@Composable
fun DetalleReporteVisitante(report: Reporte, userName: String, matches: Int, navigate: (String) -> Unit) {
    Pagina {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Reporte  ", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = Color(0xFFE7EEFF), shape = RoundedCornerShape(30.dp)) {
                    Text("#${report.id.take(8)}", Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall, color = Blue, fontWeight = FontWeight.Bold)
                }
            }
            ValijaEstado(report.status)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(report.item.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Reportado por ${userName.ifBlank { "el visitante" }} · ${Fechas.mostrarHora(report.createdAt)}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (matches > 0) Surface(color = Color(0xFF007658), shape = RoundedCornerShape(14.dp),
            shadowElevation = 3.dp) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.CheckCircle, null, tint = Color(0xFFC1F6DF))
                    Column {
                        Text("NOTICIA DE CENTRAL", style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD6F7E9), fontWeight = FontWeight.Bold)
                        Text("$matches posible${if (matches == 1) "" else "s"} coincidencia${if (matches == 1) "" else "s"} encontrada${if (matches == 1) "" else "s"}",
                            style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("El personal de Plaza Norte halló artículos con características similares. La pertenencia debe verificarse presencialmente.",
                            style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
                Button({ navigate(RutasNav.matches(report.id)) }, Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Blue),
                    shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Outlined.Visibility, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ver posibles coincidencias ($matches)")
                }
            }
        }

        Box(Modifier.fillMaxWidth().height(250.dp)) {
            Fotografia(report.item.photoUrl.orEmpty().ifBlank { report.item.photo }, Modifier.fillMaxSize())
            if (report.item.photo.isNotBlank()) Surface(Modifier.align(Alignment.BottomEnd).padding(10.dp),
                color = Color(0xCC263547), shape = RoundedCornerShape(30.dp)) {
                Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.PhotoCamera, null, Modifier.size(14.dp), tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Foto referencial subida", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Inventory2, null, Modifier.size(19.dp), tint = Blue)
                    Spacer(Modifier.width(6.dp))
                    Text("Detalles del objeto", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                FilaDetalle(Icons.Outlined.Category, "Categoría",
                    report.item.category + if (report.item.category == "Otros" && report.item.otherCategory.isNotBlank())
                        " · ${report.item.otherCategory}" else "")
                FilaDetalle(Icons.Outlined.CalendarMonth, "Fecha de la pérdida", Fechas.mostrar(report.item.date))
                FilaDetalle(Icons.Outlined.LocationOn, "Lugar aproximado", report.item.place)
                FilaDetalle(Icons.Outlined.Description, "Descripción", report.item.description)
                if (report.item.comments.isNotBlank())
                    FilaDetalle(Icons.Outlined.ChatBubbleOutline, "Comentarios adicionales", report.item.comments)
            }
        }

        if (report.status != EstadoReporte.REGISTERED) Surface(color = Color(0xFFE0EAFF),
            shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Icon(Icons.Outlined.LockClock, null, Modifier.size(21.dp), tint = Blue)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(when (report.status) {
                        EstadoReporte.IN_PROGRESS -> "Reporte en revisión activa"
                        EstadoReporte.RECOVERED -> "Reporte recuperado"
                        EstadoReporte.NOT_RECOVERED -> "Reporte cerrado"
                        else -> ""
                    }, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("Este reporte se encuentra en estado «${report.status.label}» y no puede editarse directamente. Solo los reportes «Registrado» admiten edición.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Button({ navigate(RutasNav.editLost(report.id)) }, Modifier.fillMaxWidth(),
            enabled = report.status == EstadoReporte.REGISTERED,
            shape = RoundedCornerShape(10.dp)) {
            Icon(Icons.Outlined.Edit, null, Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text("Editar reporte")
        }
        if (report.status != EstadoReporte.REGISTERED)
            Text("La edición directa solo está permitida cuando el estado es «Registrado».",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Icon(Icons.Outlined.Info, null, tint = Blue)
                Column {
                    Text("¿Tienes dudas sobre tu reporte?", style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold)
                    Text("Acude al personal de atención en el centro comercial.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ValijaEstado(status: EstadoReporte) {
    val color = when (status) {
        EstadoReporte.REGISTERED -> Color(0xFF17558E)
        EstadoReporte.IN_PROGRESS -> Color(0xFF9B5A00)
        EstadoReporte.RECOVERED -> Color(0xFF12684D)
        EstadoReporte.NOT_RECOVERED -> Color(0xFF5B6472)
    }
    val background = when (status) {
        EstadoReporte.REGISTERED -> Color(0xFFE2EEFF)
        EstadoReporte.IN_PROGRESS -> Color(0xFFFFECCD)
        EstadoReporte.RECOVERED -> Color(0xFFD4F6E5)
        EstadoReporte.NOT_RECOVERED -> Color(0xFFE9ECF2)
    }
    Surface(color = background, shape = CircleShape) {
        Text("● ${status.label}", Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun FilaDetalle(icon: ImageVector, label: String, value: String) {
    Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(9.dp)) {
        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.Top) {
            Icon(icon, null, Modifier.size(20.dp), tint = Blue)
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
