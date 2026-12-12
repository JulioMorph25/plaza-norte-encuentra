package pe.edu.upc.plazanorte.presentation.screens.reportes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.EstadoReporte
import pe.edu.upc.plazanorte.domain.model.Reporte
import pe.edu.upc.plazanorte.presentation.common.EstadoVacio
import pe.edu.upc.plazanorte.presentation.common.Fechas
import pe.edu.upc.plazanorte.presentation.common.Fotografia
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.common.coloresCampo
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import pe.edu.upc.plazanorte.ui.theme.Blue

@Composable
fun MisReportesVisitante(
    allReports: List<Reporte>, visibleReports: List<Reporte>, filter: String?, onFilter: (String?) -> Unit,
    query: String, onQuery: (String) -> Unit, showSearch: Boolean, navigate: (String) -> Unit
) {
    val filters = listOf(null, EstadoReporte.IN_PROGRESS.name, EstadoReporte.REGISTERED.name,
        EstadoReporte.RECOVERED.name, EstadoReporte.NOT_RECOVERED.name)
    Pagina {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mis reportes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Button({ navigate(RutasNav.NEW_LOST) }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nuevo")
                }
            }
            Text("Registra la información del objeto para facilitar su búsqueda.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (showSearch) OutlinedTextField(query, onQuery, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("Buscar por nombre o código") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) }, shape = RoundedCornerShape(12.dp),
            colors = coloresCampo())
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            filters.forEach { key ->
                val status = EstadoReporte.entries.find { it.name == key }
                val count = if (status == null) allReports.size else allReports.count { it.status == status }
                val label = if (status == null) "Todos" else status.label
                val dotColor = when (status) {
                    null -> Color(0xFF07599D)
                    EstadoReporte.IN_PROGRESS -> Color(0xFFF1A216)
                    EstadoReporte.REGISTERED -> Color(0xFF1976B5)
                    EstadoReporte.RECOVERED -> Color(0xFF168364)
                    EstadoReporte.NOT_RECOVERED -> Color(0xFF788397)
                }
                FilterChip(selected = filter == key, onClick = { onFilter(key) },
                    label = { Text("$label ($count)") },
                    leadingIcon = { Box(Modifier.size(8.dp).background(dotColor, CircleShape)) },
                    shape = RoundedCornerShape(50.dp))
            }
        }
        if (visibleReports.isEmpty()) EstadoVacio("No hay reportes para mostrar",
            "Prueba otro filtro o registra una nueva pérdida.")
        visibleReports.sortedByDescending { it.createdAt }.forEach { report ->
            TarjetaMisReportes(report) { navigate(RutasNav.report(report.id)) }
        }
        Surface(color = Color(0xFFE1EBFF), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(Icons.Outlined.AddCircleOutline, null, tint = Blue)
                    Column {
                        Text("¿Olvidaste otro artículo en el centro comercial?",
                            style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Registra la información del objeto para facilitar su búsqueda.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Button({ navigate(RutasNav.NEW_LOST) }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Outlined.AddCircleOutline, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Registrar nueva pérdida")
                }
            }
        }
    }
}

@Composable
private fun TarjetaMisReportes(report: Reporte, onClick: () -> Unit) {
    val badgeColor = when (report.status) {
        EstadoReporte.IN_PROGRESS -> Color(0xFFFFEBC9)
        EstadoReporte.REGISTERED -> Color(0xFFDCEBFF)
        EstadoReporte.RECOVERED -> Color(0xFFAFF4CF)
        EstadoReporte.NOT_RECOVERED -> Color(0xFFE6EAF2)
    }
    val badgeText = when (report.status) {
        EstadoReporte.IN_PROGRESS -> Color(0xFF9B5A00)
        EstadoReporte.REGISTERED -> Color(0xFF174F88)
        EstadoReporte.RECOVERED -> Color(0xFF156A50)
        EstadoReporte.NOT_RECOVERED -> Color(0xFF5B6472)
    }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Fotografia(report.item.photoUrl.orEmpty().ifBlank { report.item.photo }, Modifier.size(78.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = badgeColor, shape = RoundedCornerShape(50.dp)) {
                            Text("● ${report.status.label}", Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall, color = badgeText)
                        }
                        Text(if (report.status == EstadoReporte.RECOVERED) "Entregado"
                            else report.item.place.ifBlank { "Plaza Norte" },
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 5.dp))
                    }
                    Text(report.item.name, fontWeight = FontWeight.Bold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                    Text(report.item.category, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(4.dp))
                        Text(Fechas.mostrar(report.item.date), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
            HorizontalDivider(color = Color(0xFFF2F3F7))
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(when (report.status) {
                    EstadoReporte.IN_PROGRESS -> "Seguimiento de la búsqueda activo"
                    EstadoReporte.REGISTERED -> "Búsqueda de cotejo activa"
                    EstadoReporte.RECOVERED -> "Pertenencia entregada"
                    EstadoReporte.NOT_RECOVERED -> "Reporte cerrado"
                }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Ver detalle", style = MaterialTheme.typography.labelMedium, color = Blue)
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(17.dp), tint = Blue)
            }
        }
    }
}
