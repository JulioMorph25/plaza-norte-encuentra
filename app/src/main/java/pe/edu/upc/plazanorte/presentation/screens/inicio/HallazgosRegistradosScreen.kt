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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.ObjetoEncontrado
import pe.edu.upc.plazanorte.domain.model.Reporte
import pe.edu.upc.plazanorte.presentation.common.Fechas
import pe.edu.upc.plazanorte.presentation.common.Fotografia
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

@Composable
fun HallazgosRegistradosScreen(state: InicioUiState, navigate: (String) -> Unit) {
    val hallazgos = state.snapshot.found.sortedByDescending { it.createdAt }
    Pagina {
        Text("Objetos encontrados", style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold)
        Text("Aquí aparecen los artículos registrados por el personal. Las coincidencias son sugerencias para verificar en persona.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(color = Color(0xFFEAF0FF), shape = RoundedCornerShape(11.dp)) {
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Info, null, Modifier.size(18.dp), tint = Color(0xFF07599F))
                Text("El cotejo requiere la misma categoría y al menos dos palabras descriptivas en común con un reporte activo. La foto no se compara automáticamente.",
                    style = MaterialTheme.typography.bodySmall, color = Color(0xFF344D73))
            }
        }
        Button({ navigate(RutasNav.NEW_FOUND) }, Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)) {
            Icon(Icons.Outlined.AddAPhoto, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Registrar otro hallazgo")
        }
        if (hallazgos.isEmpty()) {
            Surface(Modifier.fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(12.dp)) {
                Text("Todavía no hay hallazgos registrados.", Modifier.padding(16.dp))
            }
        }
        hallazgos.forEach { hallazgo ->
            val reportes = state.snapshot.matches.filter { it.foundId == hallazgo.id }
                .mapNotNull { match -> state.snapshot.reports.find { it.id == match.reportId } }
                .distinctBy { it.id }
            TarjetaHallazgo(hallazgo, reportes) { id -> navigate(RutasNav.report(id)) }
        }
    }
}

@Composable
private fun TarjetaHallazgo(hallazgo: ObjetoEncontrado, reports: List<Reporte>, onReport: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(13.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Fotografia(hallazgo.item.photoUrl.orEmpty().ifBlank { hallazgo.item.photo }, Modifier.size(80.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("#${hallazgo.id.take(8)}", color = Color(0xFF07599F),
                        style = MaterialTheme.typography.labelSmall)
                    Text(hallazgo.item.name, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    Text(hallazgo.item.category, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Registrado el ${Fechas.mostrarHora(hallazgo.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(hallazgo.item.description, style = MaterialTheme.typography.bodySmall)
            if (hallazgo.item.place.isNotBlank()) Text("Lugar: ${hallazgo.item.place}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Surface(color = if (hallazgo.available) Color(0xFFE0F5EA) else Color(0xFFE9ECF2), shape = CircleShape) {
                    Text(if (hallazgo.available) "Disponible" else "Entregado",
                        Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hallazgo.available) Color(0xFF087457) else Color(0xFF5F6B7B))
                }
                Text(if (reports.isEmpty()) "Sin coincidencias automáticas" else
                    "${reports.size} posible(s) coincidencia(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reports.isEmpty()) Color(0xFF5F6B7B) else Color(0xFF07599F))
            }
            reports.forEach { report ->
                TextButton({ onReport(report.id) }, Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.FindInPage, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("${report.item.name} · #${report.id.take(8)} (${report.status.label})")
                }
            }
        }
    }
}
