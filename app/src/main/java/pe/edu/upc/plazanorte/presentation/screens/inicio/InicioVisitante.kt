package pe.edu.upc.plazanorte.presentation.screens.inicio

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.EstadoReporte
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import pe.edu.upc.plazanorte.ui.theme.Blue

@Composable
fun InicioVisitante(state: InicioUiState, navigate: (String) -> Unit) {
    val reports = state.snapshot.reports
    val match = state.snapshot.matches.firstOrNull()
    val matchedReport = reports.find { it.id == match?.reportId }
    var coincidenciaOculta by rememberSaveable(match?.reportId) { mutableStateOf(false) }
    val reciente = reports.maxByOrNull { it.createdAt }
    Pagina {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("¡Hola, ${state.user?.name?.substringBefore(' ')}!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Bienvenido a Plaza Norte Encuentra", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(Modifier.size(46.dp), shape = CircleShape, color = Color(0xFFDCEBF5)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.WavingHand, null, tint = Blue) }
            }
        }

        Card(onClick = { navigate(RutasNav.NEW_LOST) }, modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0861B5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), shape = RoundedCornerShape(15.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(Modifier.size(46.dp), shape = RoundedCornerShape(10.dp), color = Color(0xFF3481CA)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.AddCircleOutline, null, tint = Color.White) }
                }
                Column(Modifier.weight(1f)) {
                    Text("Reportar objeto perdido", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Registra los datos de tu pertenencia extraviada", color = Color.White, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Color.White)
            }
        }

        if (match != null && matchedReport != null && !coincidenciaOculta) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE2ECFF)), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("●  ESTADO: ${matchedReport.status.label.uppercase()}", color = Color(0xFF16765B), style = MaterialTheme.typography.labelSmall)
                    Text(matchedReport.item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Se registró un objeto similar. Revisa sus características y confirma con el personal.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button({ navigate(RutasNav.matches(match.reportId)) }, Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Outlined.Verified, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Consultar coincidencias")
                        }
                        IconButton({ coincidenciaOculta = true }) { Icon(Icons.Outlined.Close, "Ocultar coincidencia") }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Resumen de tus reportes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            TextButton({ navigate(RutasNav.REPORTS) }) { Text("Ver todos (${reports.size})") }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            ResumenChip("●  ${reports.size} Reportes en total", Color(0xFF07599D))
            ResumenChip("●  ${reports.count { it.status == EstadoReporte.IN_PROGRESS }} En proceso", Color(0xFF078366))
            ResumenChip("●  ${reports.count { it.status == EstadoReporte.REGISTERED }} Registrado", Color(0xFF64748B))
        }

        if (reciente == null) EstadoVacio("Aún no hay reportes", "Registra tu pérdida para iniciar la búsqueda.")
        else Card(onClick = { navigate(RutasNav.report(reciente.id)) }, modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Fotografia(reciente.item.photoUrl.orEmpty().ifBlank { reciente.item.photo }, Modifier.size(72.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("#${reciente.id.take(8)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(reciente.item.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Registrado el ${Fechas.mostrarHora(reciente.createdAt)}", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(reciente.item.place, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Outlined.Info, null, Modifier.size(17.dp), tint = Color(0xFF16765B))
                        Text("Estado: ${reciente.status.label}", color = Color(0xFF16765B), style = MaterialTheme.typography.labelMedium)
                    }
                    Text("Detalles  ›", color = Blue, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("¿Cómo funciona?", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Recuperar tus pertenencias es un proceso seguro", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PasoInicio("1", "Registra tu pérdida", "Detalla la información de tu artículo", Modifier.weight(1f))
                    PasoInicio("2", "Consulta posibles coincidencias", "Revisa objetos hallados similares", Modifier.weight(1f))
                    PasoInicio("3", "Acude al personal", "Valida tu pertenencia presencialmente", Modifier.weight(1f))
                }
                Surface(color = Color.White, shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.SupportAgent, null, Modifier.size(19.dp), tint = Blue)
                        Text("Orientación y verificación con el personal de Plaza Norte",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumenChip(texto: String, color: Color) {
    Surface(color = Color(0xFFEAF0FF), shape = CircleShape) {
        Text(texto, Modifier.padding(horizontal = 11.dp, vertical = 7.dp), color = color,
            style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PasoInicio(numero: String, titulo: String, detalle: String, modifier: Modifier = Modifier) {
    Surface(modifier.height(150.dp), color = Color.White, shape = RoundedCornerShape(10.dp)) {
        Column(Modifier.fillMaxSize().padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Surface(Modifier.size(28.dp), color = Color(0xFFDDEAFF), shape = CircleShape) {
                Box(contentAlignment = Alignment.Center) { Text(numero, style = MaterialTheme.typography.labelMedium) }
            }
            Spacer(Modifier.height(6.dp))
            Text(titulo, Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold, minLines = 2, textAlign = TextAlign.Center)
            Spacer(Modifier.height(5.dp))
            Text(detalle, Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}
