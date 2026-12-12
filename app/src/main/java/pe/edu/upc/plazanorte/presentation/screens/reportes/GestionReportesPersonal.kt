package pe.edu.upc.plazanorte.presentation.screens.reportes

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pe.edu.upc.plazanorte.domain.model.EstadoReporte
import pe.edu.upc.plazanorte.domain.model.Reporte
import pe.edu.upc.plazanorte.presentation.common.EstadoVacio
import pe.edu.upc.plazanorte.presentation.common.Fechas
import pe.edu.upc.plazanorte.presentation.common.Fotografia
import pe.edu.upc.plazanorte.presentation.common.coloresCampo
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

private val azulGestion = Color(0xFF07599F)
private val tintaGestion = Color(0xFF17243A)
private val grisGestion = Color(0xFF647084)

@Composable
fun GestionReportesPersonal(all: List<Reporte>, visible: List<Reporte>, coincidencias: Set<String>,
    filter: String?, onFilter: (String?) -> Unit, query: String, onQuery: (String) -> Unit,
    focusSearch: Boolean, navigate: (String) -> Unit) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val requester = androidx.compose.runtime.remember { FocusRequester() }
    LaunchedEffect(focusSearch) { if (focusSearch) requester.requestFocus() }
    val filters = listOf(null, EstadoReporte.REGISTERED.name, EstadoReporte.IN_PROGRESS.name,
        EstadoReporte.RECOVERED.name, EstadoReporte.NOT_RECOVERED.name)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth().verticalScroll(scroll)
            .padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Gestión de reportes", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = tintaGestion)
                Text("Visualiza y gestiona las solicitudes de visitantes resguardando su privacidad.",
                    style = MaterialTheme.typography.bodySmall, color = grisGestion)
            }
            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth().focusRequester(requester), singleLine = true,
                placeholder = { Text("Buscar por código o nombre") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                shape = RoundedCornerShape(12.dp), colors = coloresCampo(Color.White))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                filters.forEach { key ->
                    val status = EstadoReporte.entries.find { it.name == key }
                    val count = if (status == null) all.size else all.count { it.status == status }
                    val dot = colorEstado(status)
                    FilterChip(selected = filter == key, onClick = { onFilter(key) },
                        label = { Text("${status?.label ?: "Todos"}  $count") },
                        leadingIcon = { Box(Modifier.size(8.dp).background(dot, CircleShape)) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color(0xFFEAF0FF),
                            selectedContainerColor = if (key == null) azulGestion else Color(0xFFDAE8FF),
                            selectedLabelColor = if (key == null) Color.White else tintaGestion,
                            selectedLeadingIconColor = if (key == null) Color.White else dot),
                        border = null)
                }
            }
            Surface(color = Color(0xFFEDF2FF), shape = RoundedCornerShape(11.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(Icons.Outlined.Shield, null, Modifier.size(20.dp), tint = azulGestion)
                    Text("Modo reservado: datos de contacto ocultos para proteger al usuario.",
                        style = MaterialTheme.typography.bodySmall, color = Color(0xFF344D73))
                }
            }
            if (visible.isEmpty()) EstadoVacio("No hay reportes para mostrar",
                "Prueba con otro nombre, código o estado.")
            visible.sortedByDescending { it.createdAt }.forEach { report ->
                TarjetaGestionPersonal(report, report.id in coincidencias) {
                    navigate(RutasNav.report(report.id))
                }
            }
            if (visible.isNotEmpty()) TextButton({ scope.launch { scroll.animateScrollTo(0) } },
                Modifier.align(Alignment.CenterHorizontally)) {
                Icon(Icons.Outlined.KeyboardArrowUp, null, Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Volver arriba")
            }
        }
    }
}

@Composable
private fun TarjetaGestionPersonal(report: Reporte, hasMatch: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Fotografia(report.item.photoUrl.orEmpty().ifBlank { report.item.photo }, Modifier.size(78.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("#${report.id.take(8)}", color = azulGestion,
                            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        BadgeEstadoGestion(report.status)
                    }
                    Text(report.item.name, color = tintaGestion, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(report.item.category, color = grisGestion, style = MaterialTheme.typography.bodySmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(14.dp), tint = grisGestion)
                        Spacer(Modifier.width(3.dp))
                        Text(Fechas.mostrar(report.item.date), color = grisGestion,
                            style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val footer = when {
                    report.status == EstadoReporte.RECOVERED -> "Entregado al titular"
                    report.status == EstadoReporte.NOT_RECOVERED -> "Reporte cerrado"
                    hasMatch -> "Coincidencia preliminar"
                    report.item.place.isNotBlank() -> report.item.place
                    else -> "Pendiente de revisión"
                }
                Icon(if (hasMatch || report.status == EstadoReporte.RECOVERED) Icons.Outlined.Verified
                    else Icons.Outlined.Place, null, Modifier.size(17.dp), tint = colorEstado(report.status))
                Text(footer, Modifier.weight(1f), color = grisGestion,
                    style = MaterialTheme.typography.bodySmall, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
                Button(onClick, shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (report.status == EstadoReporte.RECOVERED ||
                            report.status == EstadoReporte.NOT_RECOVERED) Color(0xFFE3EDFF) else azulGestion,
                        contentColor = if (report.status == EstadoReporte.RECOVERED ||
                            report.status == EstadoReporte.NOT_RECOVERED) azulGestion else Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
                    Text(if (report.status == EstadoReporte.RECOVERED ||
                        report.status == EstadoReporte.NOT_RECOVERED) "Ver reporte" else "Atender reporte",
                        style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.width(4.dp))
                    Icon(if (report.status == EstadoReporte.RECOVERED ||
                        report.status == EstadoReporte.NOT_RECOVERED) Icons.Outlined.Visibility
                        else Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun BadgeEstadoGestion(status: EstadoReporte) {
    Surface(color = when (status) {
        EstadoReporte.REGISTERED -> Color(0xFFE2EBFF)
        EstadoReporte.IN_PROGRESS -> Color(0xFFFFF1D3)
        EstadoReporte.RECOVERED -> Color(0xFFB7F4D7)
        EstadoReporte.NOT_RECOVERED -> Color(0xFFE6EAF0)
    }, shape = CircleShape) {
        Text("● ${status.label}", Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            color = colorEstado(status), style = MaterialTheme.typography.labelSmall)
    }
}

private fun colorEstado(status: EstadoReporte?): Color = when (status) {
    null -> Color(0xFF07599F)
    EstadoReporte.REGISTERED -> Color(0xFF2168A6)
    EstadoReporte.IN_PROGRESS -> Color(0xFFA46A00)
    EstadoReporte.RECOVERED -> Color(0xFF087957)
    EstadoReporte.NOT_RECOVERED -> Color(0xFF667184)
}
