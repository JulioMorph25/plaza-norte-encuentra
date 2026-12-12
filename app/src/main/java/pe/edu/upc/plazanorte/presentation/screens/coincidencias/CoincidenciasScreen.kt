package pe.edu.upc.plazanorte.presentation.screens.coincidencias

import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*

import pe.edu.upc.plazanorte.presentation.common.*

import pe.edu.upc.plazanorte.ui.theme.*

@Composable fun CoincidenciasScreen(id: String, state: CoincidenciasUiState, navigate: (String) -> Unit) {
    val report = state.snapshot.reports.find { it.id == id }
    val found = state.snapshot.matches.filter { it.reportId == id }.mapNotNull { match -> state.snapshot.found.find { it.id == match.foundId } }
    Pagina {
        Encabezado("Posibles coincidencias", "${report?.item?.name ?: "Reporte"} · $id")
        Informacion("Estos objetos podrían coincidir con tu reporte. La propiedad debe verificarse con el personal autorizado.")
        if (found.isEmpty()) EstadoVacio("Todavía no hay coincidencias", "Podrás revisarlas aquí cuando se registre un objeto similar.")
        found.forEach { item -> Panel {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { Fotografia(item.item.photoUrl.orEmpty().ifBlank { item.item.photo }, Modifier.size(85.dp)); Column(Modifier.weight(1f)) { Text(item.id, color = Blue); Text(item.item.name, fontWeight = FontWeight.Bold); Text(item.item.category); Text(item.item.place) } }
            BotonPrincipal("Ver detalle de coincidencia") { navigate(RutasNav.match(id, item.id)) }
        } }
    }
}
