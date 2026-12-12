package pe.edu.upc.plazanorte.presentation.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*
import java.io.File
import java.util.UUID

import pe.edu.upc.plazanorte.ui.theme.*

private suspend fun importPhoto(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
        val output = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192); var total = 0
        while (true) { val count = input.read(buffer); if (count < 0) break; total += count; require(total <= 8 * 1024 * 1024) { "La imagen debe pesar hasta 8 MB." }; output.write(buffer, 0, count) }; output.toByteArray() } ?: error("No se pudo abrir la imagen.")
    require(bytes.size <= 8 * 1024 * 1024) { "La imagen debe pesar hasta 8 MB." }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }; BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Selecciona una fotografía válida." }
    var sample = 1; while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample }) ?: error("No se pudo leer la fotografía.")
    val file = File(context.filesDir, "photos/${UUID.randomUUID()}.jpg"); file.parentFile?.mkdirs()
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }; bitmap.recycle(); file.absolutePath
}

@Composable fun SelectorFotografia(photo: String, onPhoto: (String) -> Unit, required: Boolean, preview: String = photo,
    showHeader: Boolean = true, prominent: Boolean = false) {
    val context = LocalContext.current; val scope = rememberCoroutineScope()
    var cameraUri by rememberSaveable { mutableStateOf("") }; var error by remember { mutableStateOf<String?>(null) }; var loading by remember { mutableStateOf(false) }
    fun import(uri: Uri) { scope.launch { loading = true; error = null; try { onPhoto(importPhoto(context, uri)) } catch (e: Exception) { error = e.message ?: "No se pudo importar la fotografía." } finally { loading = false } } }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(::import) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok && cameraUri.isNotEmpty()) import(Uri.parse(cameraUri)) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showHeader) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (required) "Fotografía del objeto *" else "Fotografía de referencia", style = MaterialTheme.typography.labelLarge)
            if (!required) Text("Opcional", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (photo.isNotBlank()) Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
            if (prominent) Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Fotografia(preview, Modifier.fillMaxWidth().height(205.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, null, Modifier.size(18.dp), tint = Color(0xFF168364))
                    Spacer(Modifier.width(5.dp))
                    Text("Fotografía adjuntada", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                    TextButton({ picker.launch(arrayOf("image/*")) }) { Text("Cambiar") }
                    TextButton({ onPhoto("") }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                }
            } else Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Fotografia(preview, Modifier.size(72.dp))
                Column(Modifier.weight(1f)) {
                    Text("Fotografía adjuntada", style = MaterialTheme.typography.labelMedium)
                    Text("Imagen lista para el reporte", style = MaterialTheme.typography.bodySmall)
                    Row {
                        TextButton({ picker.launch(arrayOf("image/*")) }, contentPadding = PaddingValues(0.dp)) { Text("Cambiar") }
                        TextButton({ onPhoto("") }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                    }
                }
                Icon(Icons.Outlined.CheckCircle, null, tint = Color(0xFF168364))
            }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (photo.isBlank()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ picker.launch(arrayOf("image/*")) }, enabled = !loading, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.PhotoLibrary, null, Modifier.size(18.dp)); Spacer(Modifier.width(5.dp)); Text("Galería") }
            OutlinedButton({
                runCatching {
                    val file = File(context.filesDir, "photos/capture-${UUID.randomUUID()}.jpg"); file.parentFile?.mkdirs()
                    cameraUri = FileProvider.getUriForFile(context, "${context.packageName}.files", file).toString(); camera.launch(Uri.parse(cameraUri))
                }.onFailure { error = "No hay una cámara disponible. Selecciona una foto de la galería." }
            }, enabled = !loading, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.PhotoCamera, null, Modifier.size(18.dp)); Spacer(Modifier.width(5.dp)); Text("Cámara") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

