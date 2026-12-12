package pe.edu.upc.plazanorte.presentation.screens.reportes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.Coincidencia
import pe.edu.upc.plazanorte.domain.model.EstadoReporte
import pe.edu.upc.plazanorte.domain.model.Reporte
import pe.edu.upc.plazanorte.presentation.common.Fechas
import pe.edu.upc.plazanorte.presentation.common.Fotografia
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

private val azulEstado = Color(0xFF07599F)
private val tintaEstado = Color(0xFF17243A)
private val grisEstado = Color(0xFF647084)

@Composable
fun ActualizarReportePersonal(report: Reporte, matches: List<Coincidencia>, state: DetalleReporteUiState,
    vm: DetalleReporteViewModel, navigate: (String) -> Unit) {
    var selected by rememberSaveable(report.id, report.status) { mutableStateOf(report.status.name) }
    var verified by rememberSaveable(report.id) { mutableStateOf(false) }
    var selectedFound by rememberSaveable(report.id) { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf(false) }
    val closed = report.status == EstadoReporte.RECOVERED || report.status == EstadoReporte.NOT_RECOVERED
    val target = EstadoReporte.valueOf(selected)
    val canSave = !state.busy && !closed && target != report.status &&
        (target != EstadoReporte.RECOVERED || verified && selectedFound != null)

    Pagina {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("● OPERADOR: PERSONAL AUTORIZADO", color = Color(0xFF08765A),
                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text("Plaza Norte", color = grisEstado, style = MaterialTheme.typography.labelSmall)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(color = Color(0xFFE0EAFF), shape = RoundedCornerShape(25.dp)) {
                        Text("CASO #${report.id.take(8)}", Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = tintaEstado, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(Fechas.mostrarHora(report.createdAt), color = grisEstado,
                        style = MaterialTheme.typography.bodySmall, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                }
                Text(report.item.name, color = tintaEstado, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Text("Propietario: datos de contacto reservados", color = grisEstado,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Outlined.Inventory2, null, Modifier.size(20.dp), tint = azulEstado)
                        Text("Detalles del objeto reportado", fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall)
                    }
                    Text(if (report.item.photo.isBlank()) "Sin imagen" else "1 imagen anexa",
                        color = azulEstado, style = MaterialTheme.typography.labelSmall)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Fotografia(report.item.photoUrl.orEmpty().ifBlank { report.item.photo }, Modifier.size(90.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Categoría", style = MaterialTheme.typography.labelSmall, color = grisEstado)
                        Text(report.item.category + if (report.item.category == "Otros" && report.item.otherCategory.isNotBlank())
                            " · ${report.item.otherCategory}" else "", style = MaterialTheme.typography.bodyMedium)
                        Text("Fecha de pérdida: ${Fechas.mostrar(report.item.date)}",
                            style = MaterialTheme.typography.bodySmall, color = grisEstado)
                        Text("Lugar estimado", style = MaterialTheme.typography.labelSmall, color = grisEstado)
                        Text(report.item.place, style = MaterialTheme.typography.bodySmall,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(9.dp)) {
                    Column(Modifier.fillMaxWidth().padding(11.dp)) {
                        Text("Declaración textual del usuario:", style = MaterialTheme.typography.labelMedium,
                            color = grisEstado)
                        Text(report.item.description + if (report.item.comments.isNotBlank())
                            " ${report.item.comments}" else "", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (matches.isNotEmpty()) Surface(onClick = { navigate(RutasNav.matches(report.id)) },
                    color = Color(0xFFE4ECFF), shape = RoundedCornerShape(9.dp)) {
                    Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.FindInPage, null, tint = azulEstado)
                        Column(Modifier.weight(1f)) {
                            Text("Posible coincidencia en custodia", style = MaterialTheme.typography.labelMedium)
                            Text("${matches.size} objeto(s) para revisión", style = MaterialTheme.typography.bodySmall,
                                color = grisEstado)
                        }
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(17.dp), tint = azulEstado)
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Actualización del estado del reporte", Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        color = tintaEstado)
                    Surface(color = Color(0xFFD9E7FF), shape = RoundedCornerShape(6.dp)) {
                        Text("Uso interno", Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall, color = azulEstado)
                    }
                }
                Text("Selecciona el estado operativo", style = MaterialTheme.typography.labelMedium)
                EstadoReporte.entries.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        row.forEach { status ->
                            val enabled = !closed && when (status) {
                                EstadoReporte.REGISTERED -> report.status == EstadoReporte.REGISTERED
                                EstadoReporte.IN_PROGRESS -> report.status == EstadoReporte.REGISTERED ||
                                    report.status == EstadoReporte.IN_PROGRESS
                                EstadoReporte.RECOVERED -> report.status == EstadoReporte.IN_PROGRESS
                                EstadoReporte.NOT_RECOVERED -> true
                            }
                            OpcionEstado(status, selected == status.name, enabled, Modifier.weight(1f)) {
                                selected = status.name
                                verified = false
                                selectedFound = null
                            }
                        }
                    }
                }
                if (target == EstadoReporte.RECOVERED && !closed) {
                    Text("Objeto entregado", style = MaterialTheme.typography.labelMedium)
                    if (matches.isEmpty()) Text("No hay coincidencias disponibles para registrar la entrega.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    matches.forEach { match ->
                        val found = state.snapshot.found.find { it.id == match.foundId }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selectedFound == match.foundId, { selectedFound = match.foundId })
                            Text(found?.item?.name ?: "Objeto #${match.foundId.take(8)}",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Checkbox(verified, { verified = it })
                        Text("Confirmo la verificación presencial y entrega al titular.",
                            Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
                Surface(color = Color(0xFFE0EAFF), shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Info, null, Modifier.size(20.dp), tint = azulEstado)
                        Column {
                            Text("INDICACIÓN IMPORTANTE", color = azulEstado,
                                style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("El estado Recuperado corresponde únicamente a una pertenencia verificada en persona y entregada por personal autorizado.",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (closed) Text("Caso cerrado. La información se conserva para consulta.",
                    style = MaterialTheme.typography.bodySmall, color = grisEstado)
                else Button({ confirm = true }, Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    enabled = canSave, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Outlined.Save, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Guardar estado", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Confirmar actualización") },
        text = { Text("El reporte cambiará a ${target.label}.") },
        confirmButton = { TextButton({
            confirm = false
            vm.status(report.id, target, verified, selectedFound)
        }) { Text("Confirmar") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Cancelar") } })
}

@Composable
private fun OpcionEstado(status: EstadoReporte, selected: Boolean, enabled: Boolean,
    modifier: Modifier, onClick: () -> Unit) {
    val background = if (selected) azulEstado else Color(0xFFEAF0FF)
    val foreground = if (selected) Color.White else if (enabled) tintaEstado else Color(0xFF8792A6)
    Surface(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 72.dp),
        color = background, shape = RoundedCornerShape(10.dp)) {
        Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            RadioButton(selected, onClick, enabled = enabled,
                modifier = Modifier.size(22.dp),
                colors = RadioButtonDefaults.colors(selectedColor = if (selected) Color.White else azulEstado,
                    unselectedColor = foreground))
            Column {
                Text(status.label, style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold, color = foreground)
                Text(when (status) {
                    EstadoReporte.REGISTERED -> "Recibido en sistema"
                    EstadoReporte.IN_PROGRESS -> "En búsqueda o cotejo"
                    EstadoReporte.RECOVERED -> "Entregado al titular"
                    EstadoReporte.NOT_RECOVERED -> "Caso archivado"
                }, style = MaterialTheme.typography.labelSmall, color = foreground, maxLines = 2)
            }
        }
    }
}
