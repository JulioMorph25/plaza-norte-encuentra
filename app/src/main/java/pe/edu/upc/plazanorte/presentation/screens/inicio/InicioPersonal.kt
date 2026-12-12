package pe.edu.upc.plazanorte.presentation.screens.inicio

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.EstadoReporte
import pe.edu.upc.plazanorte.domain.model.Reporte
import pe.edu.upc.plazanorte.presentation.common.Fotografia
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val azulPersonal = Color(0xFF07599F)
private val tintaPersonal = Color(0xFF12233B)
private val grisPersonal = Color(0xFF596577)

@Composable
fun InicioPersonal(state: InicioUiState, navigate: (String) -> Unit) {
    val reports = state.snapshot.reports
    val prioridad = reports.filter { it.status == EstadoReporte.IN_PROGRESS }
        .maxByOrNull { it.createdAt }
    val fecha = LocalDate.now()
    val reportesDelMes = reports.filter { it.createdAt.startsWith(fecha.toString().take(7)) }
    val idioma = Locale.forLanguageTag("es-PE")
    val mes = fecha.format(DateTimeFormatter.ofPattern("MMMM yyyy", idioma))
        .replaceFirstChar { it.uppercase() }
    Pagina {
        Card(colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Custodia · Plaza Norte Lima", color = azulPersonal,
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(fecha.format(DateTimeFormatter.ofPattern("dd MMM yyyy", idioma)),
                        color = grisPersonal, style = MaterialTheme.typography.labelSmall)
                }
                Text("Bienvenido, ${state.user?.name?.substringBefore(' ') ?: "Agente"}",
                    color = tintaPersonal, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Gestión y control de objetos hallados en el centro comercial Plaza Norte.",
                    color = grisPersonal, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("Acciones operativas", color = tintaPersonal,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Prioridad alta", color = azulPersonal, style = MaterialTheme.typography.labelMedium)
        }
        AccionPersonal(Icons.Outlined.AddAPhoto, "Acción inmediata", "Registrar objeto encontrado",
            "Ingresar nuevo artículo hallado en pasillos, patio de comidas o estacionamientos.",
            "Registrar hallazgo", true) { navigate(RutasNav.NEW_FOUND) }
        AccionPersonal(Icons.Outlined.Inventory2, null, "Hallazgos registrados",
            "Consulta los objetos encontrados y sus posibles coincidencias con reportes de pérdida.",
            "Ver hallazgos (${state.snapshot.found.size})", false) { navigate(RutasNav.FOUND_LIST) }
        AccionPersonal(Icons.Outlined.FolderOpen, null, "Gestionar reportes",
            "Revisar alertas ciudadanas de extravío, validar datos y actualizar estados de los reportes.",
            "Ver todos los reportes", false) { navigate(RutasNav.REPORTS) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("Reportes registrados", color = tintaPersonal,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(mes, color = azulPersonal, style = MaterialTheme.typography.labelMedium)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            IndicadorPersonal(Icons.Outlined.Inventory2, reportesDelMes.count { it.status == EstadoReporte.REGISTERED },
                "Registrados", Color(0xFFE2EDFF), azulPersonal, Modifier.weight(1f))
            IndicadorPersonal(Icons.Outlined.Autorenew, reportesDelMes.count { it.status == EstadoReporte.IN_PROGRESS },
                "En proceso", Color(0xFFE5EDFF), azulPersonal, Modifier.weight(1f))
            IndicadorPersonal(Icons.Outlined.CheckCircleOutline, reportesDelMes.count { it.status == EstadoReporte.RECOVERED },
                "Recuperados", Color(0xFFB7F8DC), Color(0xFF007C60), Modifier.weight(1f))
            IndicadorPersonal(Icons.Outlined.AssignmentLate, reportesDelMes.count { it.status == EstadoReporte.NOT_RECOVERED },
                "No recuperados", Color(0xFFE5EDFF), azulPersonal, Modifier.weight(1f))
        }
        Text("Atención prioritaria", color = tintaPersonal,
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (prioridad == null) {
            Surface(Modifier.fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(14.dp)) {
                Text("No hay reportes en proceso por atender.", Modifier.padding(17.dp),
                    color = grisPersonal, style = MaterialTheme.typography.bodyMedium)
            }
        } else PrioridadPersonal(prioridad) { navigate(RutasNav.report(prioridad.id)) }
    }
}

@Composable
private fun AccionPersonal(icon: ImageVector, badge: String?, title: String, detail: String,
    button: String, primary: Boolean, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(15.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(Modifier.size(56.dp), color = Color(0xFFE4ECFF), shape = RoundedCornerShape(12.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = azulPersonal, modifier = Modifier.size(29.dp)) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (badge != null) Text(badge, color = Color(0xFF168765), style = MaterialTheme.typography.labelSmall)
                    Text(title, color = tintaPersonal, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Text(detail, color = grisPersonal, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (primary) azulPersonal else Color(0xFFDFE9FF),
                    contentColor = if (primary) Color.White else azulPersonal)) {
                Icon(if (primary) Icons.Outlined.AssignmentTurnedIn else Icons.Outlined.Checklist,
                    null, Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
                Text(button, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun IndicadorPersonal(icon: ImageVector, count: Int, label: String, background: Color,
    foreground: Color, modifier: Modifier) {
    Surface(modifier.height(116.dp), color = Color.White, shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(Modifier.size(31.dp), color = background, shape = CircleShape) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(18.dp), tint = foreground) }
            }
            Text(count.toString(), color = foreground, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            Text(label, color = tintaPersonal, style = MaterialTheme.typography.labelSmall,
                maxLines = 2, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PrioridadPersonal(report: Reporte, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Surface(Modifier.width(5.dp).height(57.dp), color = azulPersonal, shape = CircleShape) {}
            Fotografia(report.item.photoUrl.orEmpty().ifBlank { report.item.photo }, Modifier.size(55.dp))
            Column(Modifier.weight(1f)) {
                Text("#${report.id.take(8)}", color = azulPersonal, style = MaterialTheme.typography.labelSmall)
                Text(report.item.name, color = tintaPersonal, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(report.item.place, color = grisPersonal, style = MaterialTheme.typography.bodySmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(color = Color(0xFFFFF1CE), shape = CircleShape) {
                Text("En proceso", Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                    color = Color(0xFF9D6700), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
