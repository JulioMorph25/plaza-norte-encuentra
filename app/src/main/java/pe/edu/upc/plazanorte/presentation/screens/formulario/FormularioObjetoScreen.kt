package pe.edu.upc.plazanorte.presentation.screens.formulario

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*
import java.time.LocalDate

import pe.edu.upc.plazanorte.presentation.common.*

import pe.edu.upc.plazanorte.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun FormularioObjetoScreen(found: Boolean, id: String?, state: FormularioObjetoUiState, vm: FormularioObjetoViewModel,
    onReports: () -> Unit = {}, back: () -> Unit) {
    if (found) { FormularioHallazgoScreen(state, vm, onReports, back); return }
    val existing = state.snapshot.reports.find { it.id == id }
    if (id != null && (existing == null || existing.status != EstadoReporte.REGISTERED || existing.ownerId != state.user?.id)) {
        Pagina { EstadoVacio("No se puede editar", "Solo puedes modificar tus reportes en estado Registrado."); BotonPrincipal("Volver", onClick = back) }; return
    }
    val item = existing?.item ?: DatosObjeto()
    var name by rememberSaveable(id) { mutableStateOf(item.name) }; var category by rememberSaveable(id) { mutableStateOf(item.category) }
    var other by rememberSaveable(id) { mutableStateOf(item.otherCategory) }; var description by rememberSaveable(id) { mutableStateOf(item.description) }
    var date by rememberSaveable(id) { mutableStateOf(item.date) }; var place by rememberSaveable(id) { mutableStateOf(item.place) }
    var photo by rememberSaveable(id) { mutableStateOf(item.photo) }; var comments by rememberSaveable(id) { mutableStateOf(item.comments) }
    var attempted by rememberSaveable(id) { mutableStateOf(false) }
    var validationMessage by rememberSaveable(id) { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }; val context = LocalContext.current
    val invalidName = attempted && name.trim().length < 3
    val invalidCategory = attempted && (category !in categories || category == "Otros" && other.isBlank())
    val invalidDate = attempted && !found && date.isBlank()
    val invalidPlace = attempted && !found && place.isBlank()
    val invalidDescription = attempted && description.trim().length < 10
    Pagina {
        if (found) Encabezado("Registrar objeto encontrado", "Documenta el artículo recibido para su custodia.")
        else if (id != null) Encabezado("Editar reporte", "Actualiza los datos de tu pertenencia.")
        Surface(color = Color(0xFFE5EDFF), shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Info, null, tint = Color(0xFF07549A), modifier = Modifier.size(20.dp))
                Column {
                    Text("Estamos para ayudarte", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(if (found) "Registra los detalles del objeto encontrado para facilitar su custodia." else
                        "Por favor, proporciona los detalles del objeto extraviado para facilitar su búsqueda y validación por nuestro personal en Plaza Norte.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        CampoReporte("Nombre del objeto *", name, { name = it.take(120) }, Icons.Outlined.Inventory2, invalidName, example = "Mochila azul")
        Text("Describe brevemente el artículo para identificarlo rápido", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        EtiquetaReporte("Categoría *")
        ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
            OutlinedTextField(category, {}, readOnly = true, placeholder = { Text("Selecciona una categoría") },
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                leadingIcon = { Icon(Icons.Outlined.Category, null, tint = if (invalidCategory) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }, isError = invalidCategory,
                shape = RoundedCornerShape(12.dp), colors = coloresCampo(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
            ExposedDropdownMenu(expanded, { expanded = false }) { categories.forEach { value -> DropdownMenuItem(text = { Text(value) }, onClick = { category = value; expanded = false }) } }
        }
        if (category == "Otros") CampoReporte("Especifica la categoría *", other, { other = it }, Icons.Outlined.Edit, invalidCategory, example = "Indica cuál")
        EtiquetaReporte(if (found) "Fecha del hallazgo" else "Fecha aproximada de la pérdida *")
        val openCalendar = {
            val initial = runCatching { LocalDate.parse(date) }.getOrElse { LocalDate.now() }
            DatePickerDialog(context, { _, y, m, day -> date = LocalDate.of(y, m + 1, day).toString() },
                initial.year, initial.monthValue - 1, initial.dayOfMonth)
                .apply { datePicker.maxDate = System.currentTimeMillis() }.show()
        }
        Surface(Modifier.fillMaxWidth().height(56.dp).clickable(onClick = openCalendar),
            shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, if (invalidDate) MaterialTheme.colorScheme.error else Color(0xFF17191D))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(24.dp),
                    tint = if (invalidDate) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(16.dp))
                Text(if (date.isBlank()) "Selecciona una fecha" else Fechas.mostrar(date), Modifier.weight(1f),
                    color = if (date.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
            }
        }
        CampoReporte(if (found) "Lugar del hallazgo" else "Lugar aproximado de la pérdida *", place,
            { place = it }, Icons.Outlined.Storefront, invalidPlace, example = "Patio de comidas, segundo nivel")
        if (!found) Text("Plaza Norte · Nivel o zona aproximada", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        CampoReporte("Descripción detallada *", description, { description = it.take(1000) },
            Icons.Outlined.Description, invalidDescription, multiline = true,
            example = "Mochila azul marino con bolsillo frontal y cierre metálico")
        Text("Describe señas particulares que acrediten que es tu pertenencia. ${description.length}/1000",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SelectorFotografia(photo, { photo = it }, found, if (photo == item.photo) item.photoUrl.orEmpty().ifBlank { photo } else photo)
        CampoReporte("Comentarios adicionales (opcional)", comments, { comments = it.take(1000) },
            Icons.Outlined.ChatBubbleOutline, multiline = true, example = "Llevaba un llavero plateado")
        if (attempted && validationMessage.isNotBlank()) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(10.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    Text(validationMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        BotonPrincipal(if (state.busy) "Guardando…" else if (found) "Registrar objeto encontrado" else if (id == null) "Registrar reporte" else "Guardar cambios", !state.busy) {
            val draft = DatosObjeto(name.trim(), category, other.trim(), description.trim(), date, place.trim(), photo, comments.trim())
            attempted = true
            val validation = runCatching { Reglas.item(draft, found) }
            validationMessage = validation.exceptionOrNull()?.message.orEmpty()
            if (validation.isSuccess) {
                if (found) vm.saveFound(draft) else vm.saveLost(id, draft)
            }
        }
        TextButton(back, Modifier.fillMaxWidth(), enabled = !state.busy) { Text("Cancelar") }
        if (!found) Text("Si se identifica una posible coincidencia, podrás consultarla en tus reportes y recibir una notificación si las tienes habilitadas.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CampoReporte(label: String, value: String, onValueChange: (String) -> Unit,
    icon: ImageVector, error: Boolean = false, multiline: Boolean = false, example: String = "") {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        EtiquetaReporte(label)
        OutlinedTextField(value, onValueChange, Modifier.fillMaxWidth(),
            placeholder = { if (example.isNotBlank()) Text("Ej.: $example") },
            leadingIcon = { Icon(icon, null, tint = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }, isError = error,
            singleLine = !multiline, minLines = 1,
            shape = RoundedCornerShape(12.dp), colors = coloresCampo())
    }
}

@Composable
private fun EtiquetaReporte(label: String) {
    val accent = MaterialTheme.colorScheme.error
    Text(buildAnnotatedString {
        append(label.removeSuffix(" *"))
        if (label.endsWith(" *")) withStyle(SpanStyle(color = accent)) { append(" *") }
    }, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
}
