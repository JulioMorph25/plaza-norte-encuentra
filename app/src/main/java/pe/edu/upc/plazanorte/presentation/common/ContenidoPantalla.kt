package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

@Composable fun ContenidoPantalla(vm: PantallaViewModel, contenido: @Composable () -> Unit) {
    val operacion by vm.operation.collectAsStateWithLifecycle()
    LaunchedEffect(operacion.error) {
        if (operacion.error != null) {
            delay(4_000)
            vm.dismissError()
        }
    }
    Column {
        if (operacion.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        operacion.error?.let { error ->
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Text(error, Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center)
            }
        }
        Box(Modifier.weight(1f)) { contenido() }
    }
}
