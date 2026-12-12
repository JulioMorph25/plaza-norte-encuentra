package pe.edu.upc.plazanorte.presentation.screens.coincidencias

import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*

import pe.edu.upc.plazanorte.presentation.common.*

import pe.edu.upc.plazanorte.ui.theme.*

@Composable fun DetalleCoincidenciaScreen(reportId: String, foundId: String, state: DetalleCoincidenciaUiState, navigate: (String) -> Unit) {
    val item = state.snapshot.found.find { it.id == foundId }
    val linked = state.snapshot.matches.any { it.reportId == reportId && it.foundId == foundId }
    Pagina {
        if (item == null || !linked) { EstadoVacio("Coincidencia no disponible", "El objeto pudo ser entregado o la información del reporte cambió."); BotonPrincipal("Volver al reporte") { navigate(RutasNav.report(reportId)) } }
        else {
            Informacion("Posible coincidencia con tu reporte. Compara las características antes de acudir al personal.")
            Fotografia(item.item.photoUrl.orEmpty().ifBlank { item.item.photo }, Modifier.fillMaxWidth().height(280.dp)); Text("Fotografía del objeto encontrado", style = MaterialTheme.typography.labelSmall)
            Encabezado(item.item.name, item.item.category)
            Panel { DatoEtiquetado("Código del objeto", item.id); DatoEtiquetado("Fecha del hallazgo", Fechas.mostrar(item.item.date)); DatoEtiquetado("Lugar del hallazgo", item.item.place); DatoEtiquetado("Observaciones del personal", item.item.description) }
            Panel {
                Encabezado("Cómo recuperar tu objeto")
                Text("1. Acude al personal autorizado de atención o seguridad de Plaza Norte.")
                Text("2. Menciona tu código de reporte: $reportId.")
                Text("3. Describe características particulares o el contenido para verificar tu pertenencia.")
                Text("4. Si se confirma, coordina la entrega. El personal registrará el estado Recuperado.")
            }
            BotonPrincipal("Volver a coincidencias") { navigate(RutasNav.matches(reportId)) }
        }
    }
}
