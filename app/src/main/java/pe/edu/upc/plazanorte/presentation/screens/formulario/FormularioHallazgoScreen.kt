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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.DatosObjeto
import pe.edu.upc.plazanorte.domain.model.categories
import pe.edu.upc.plazanorte.domain.validation.Reglas
import pe.edu.upc.plazanorte.presentation.common.Fechas
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.common.SelectorFotografia
import pe.edu.upc.plazanorte.presentation.common.coloresCampo
import java.time.LocalDate

private val azul = Color(0xFF07599F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioHallazgoScreen(state: FormularioObjetoUiState, vm: FormularioObjetoViewModel,
    onReports: () -> Unit, back: () -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var otraCategoria by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var foto by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf("") }
    var lugar by rememberSaveable { mutableStateOf("") }
    var intento by rememberSaveable { mutableStateOf(false) }
    var mensaje by rememberSaveable { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val nombreError = intento && nombre.trim().length < 3
    val categoriaError = intento && (categoria !in categories || categoria == "Otros" && otraCategoria.isBlank())
    val descripcionError = intento && descripcion.trim().length < 10
    val fotoError = intento && foto.isBlank()

    Pagina {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            TextButton(onReports) { Icon(Icons.Outlined.ArrowBack, null, Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text("Volver a reportes") }
            Surface(color = Color(0xFFE6F4F0), shape = RoundedCornerShape(40.dp)) {
                Text("● Modo custodia", Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    color = Color(0xFF12765E), style = MaterialTheme.typography.labelSmall)
            }
        }
        Surface(color = Color(0xFFE0EAFF), shape = RoundedCornerShape(13.dp)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(37.dp), color = azul, shape = RoundedCornerShape(8.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.AddAPhoto, null, tint = Color.White) }
                }
                Column {
                    Text("Registrar hallazgo", fontWeight = FontWeight.Bold)
                    Text("Adjunta una fotografía para registrar el objeto", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        CampoHallazgo("Nombre del objeto", nombre, { nombre = it.take(120) }, Icons.Outlined.Inventory2,
            "Mochila azul marino", true, nombreError)
        Text("Describe el artículo con una frase breve y concisa para encontrarlo rápido.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        EtiquetaHallazgo("Categoría", true, error = categoriaError)
        ExposedDropdownMenuBox(menu, { menu = !menu }) {
            OutlinedTextField(categoria, {}, readOnly = true,
                placeholder = { Text("Selecciona una categoría") },
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                leadingIcon = { Icon(Icons.Outlined.Category, null,
                    tint = if (categoriaError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menu) },
                isError = categoriaError, shape = RoundedCornerShape(11.dp), colors = coloresCampo())
            ExposedDropdownMenu(menu, { menu = false }) {
                categories.forEach { value -> DropdownMenuItem(text = { Text(value) },
                    onClick = { categoria = value; menu = false }) }
            }
        }
        if (categoria == "Otros") CampoHallazgo("Especifica la categoría", otraCategoria,
            { otraCategoria = it.take(80) }, Icons.Outlined.Edit, "Indica la categoría", true, categoriaError)
        CampoHallazgo("Descripción física detallada", descripcion, { descripcion = it.take(1000) },
            Icons.Outlined.Description, "Color, material y señas distintivas", true, descripcionError, multiline = true)
        Text("Incluye detalles distintivos que solo el legítimo propietario reconocería. ${descripcion.length}/1000",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            EtiquetaHallazgo("Fotografía del objeto", true, "Indispensable", fotoError)
            Surface(color = Color(0xFFEAF4FA), shape = RoundedCornerShape(9.dp)) {
                Row(Modifier.fillMaxWidth().padding(9.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.Outlined.Verified, null, Modifier.size(17.dp), tint = azul)
                    Text("Fotografía obligatoria para ingresar a custodia", color = azul,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
            Surface(border = BorderStroke(1.dp, if (fotoError) MaterialTheme.colorScheme.error else Color.Transparent),
                shape = RoundedCornerShape(12.dp)) {
                SelectorFotografia(foto, { foto = it }, true, showHeader = false, prominent = true)
            }
        }

        Text("DATOS COMPLEMENTARIOS (OPCIONALES)", color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        EtiquetaHallazgo("Fecha del hallazgo", false, "Opcional")
        val abrirCalendario = {
            val inicial = runCatching { LocalDate.parse(fecha) }.getOrElse { LocalDate.now() }
            DatePickerDialog(context, { _, y, m, d -> fecha = LocalDate.of(y, m + 1, d).toString() },
                inicial.year, inicial.monthValue - 1, inicial.dayOfMonth)
                .apply { datePicker.maxDate = System.currentTimeMillis() }.show()
        }
        Surface(Modifier.fillMaxWidth().height(56.dp).clickable(onClick = abrirCalendario),
            shape = RoundedCornerShape(11.dp), color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, Color(0xFF17191D))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CalendarMonth, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(if (fecha.isBlank()) "Selecciona una fecha" else Fechas.mostrar(fecha),
                    color = if (fecha.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
            }
        }
        CampoHallazgo("Lugar específico del hallazgo", lugar, { lugar = it.take(200) },
            Icons.Outlined.Place, "Patio de comidas, segundo nivel", false, false)
        if (intento && mensaje.isNotBlank()) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(10.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                    Text(mensaje, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
        Button({
            intento = true
            val datos = DatosObjeto(nombre.trim(), categoria, otraCategoria.trim(), descripcion.trim(),
                fecha, lugar.trim(), foto)
            val resultado = runCatching { Reglas.item(datos, true) }
            mensaje = resultado.exceptionOrNull()?.message.orEmpty()
            if (resultado.isSuccess) vm.saveFound(datos)
        }, Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !state.busy,
            shape = RoundedCornerShape(10.dp)) {
            Icon(Icons.Outlined.AssignmentTurnedIn, null, Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(if (state.busy) "Registrando…" else "Registrar objeto encontrado", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(back, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = !state.busy,
            shape = RoundedCornerShape(10.dp)) {
            Icon(Icons.Outlined.Close, null, Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text("Cancelar")
        }
    }
}

@Composable
private fun CampoHallazgo(etiqueta: String, valor: String, cambiar: (String) -> Unit,
    icono: ImageVector, ejemplo: String, obligatorio: Boolean, error: Boolean, multiline: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        EtiquetaHallazgo(etiqueta, obligatorio, error = error)
        OutlinedTextField(valor, cambiar, Modifier.fillMaxWidth(), placeholder = { Text(ejemplo) },
            leadingIcon = { Icon(icono, null,
                tint = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
            isError = error, singleLine = !multiline, minLines = 1,
            shape = RoundedCornerShape(11.dp), colors = coloresCampo())
    }
}

@Composable
private fun EtiquetaHallazgo(texto: String, obligatorio: Boolean, marca: String? = null, error: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(buildAnnotatedString {
            append(texto)
            if (obligatorio) withStyle(SpanStyle(color = Color(0xFFC62828))) { append(" *") }
        }, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
            color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        if (marca != null) Text(marca, style = MaterialTheme.typography.labelSmall,
            color = if (obligatorio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
