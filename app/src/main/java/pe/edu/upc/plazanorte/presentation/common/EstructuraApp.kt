package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable fun EstructuraApp(title: String, showBack: Boolean, showTopBar: Boolean = true, authenticated: Boolean, busy: Boolean,
    error: String?, snackbar: SnackbarHostState, onBack: () -> Unit, onRefresh: () -> Unit,
    onProfile: () -> Unit, onSearch: () -> Unit, onDismissError: () -> Unit, bottomBar: @Composable () -> Unit,
    content: @Composable () -> Unit) {
    LaunchedEffect(error) {
        if (error != null) {
            delay(4_000)
            onDismissError()
        }
    }
    Scaffold(
        topBar = { if (showTopBar) BarraSuperiorApp(title, showBack, authenticated, busy, onBack, onRefresh, onProfile, onSearch) },
        bottomBar = bottomBar,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let {
                Surface(color = MaterialTheme.colorScheme.errorContainer) {
                    Text(it, Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
            Box(Modifier.weight(1f)) { content() }
        }
    }
}
