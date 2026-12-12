package pe.edu.upc.plazanorte.presentation.screens.recuperacion

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pe.edu.upc.plazanorte.BuildConfig
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.common.coloresCampo
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

@Composable
fun RecuperacionContrasenaScreen(state: RecuperacionContrasenaUiState, vm: RecuperacionContrasenaViewModel, navigate: (String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var intentoEnvio by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.error) {
        if (state.error != null) {
            delay(4_000)
            vm.dismissError()
        }
    }
    Pagina {
        Spacer(Modifier.height(2.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.size(82.dp), contentAlignment = Alignment.Center) {
                    Surface(Modifier.size(76.dp), shape = CircleShape, color = Color(0xFFDCEBFA)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.MarkEmailRead, null, Modifier.size(42.dp), tint = Color(0xFF07599D))
                        }
                    }
                    Surface(Modifier.align(Alignment.BottomEnd).size(27.dp), shape = CircleShape, color = Color(0xFF078366)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Restore, null, Modifier.size(18.dp), tint = Color.White)
                        }
                    }
                }
                Text("¿Olvidaste tu contraseña?", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("Ingresa el correo electrónico asociado a tu cuenta para enviarte un código de seis dígitos.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(Modifier.height(2.dp))
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Correo electrónico", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(email, { email = it; vm.clearFeedback() }, Modifier.fillMaxWidth(),
                        placeholder = { Text("ejemplo@correo.com") },
                        leadingIcon = { Icon(Icons.Outlined.Email, null) }, singleLine = true,
                        isError = (intentoEnvio && email.isBlank()) || state.error != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = coloresCampo(Color(0xFFF0F3FF)))
                }
                Button({ intentoEnvio = true; vm.recover(email) }, Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    enabled = !state.busy, shape = RoundedCornerShape(12.dp)) {
                    if (state.busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else {
                        Text("Enviar código")
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(18.dp))
                    }
                }
                val mensaje = state.error ?: state.recovery?.message
                    ?: "Si el correo está registrado, recibirás un código de seis dígitos para restablecer tu contraseña."
                val colorFondo = when {
                    state.error != null -> Color(0xFFFFE7E5)
                    state.recovery != null -> Color(0xFFE5F5EB)
                    else -> Color(0xFFEEF2FF)
                }
                Surface(color = colorFondo, shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, null, Modifier.size(20.dp), tint = Color(0xFF07599D))
                        Spacer(Modifier.width(10.dp))
                        Text(mensaje, style = MaterialTheme.typography.bodySmall)
                    }
                }
                state.recovery?.let { recovery ->
                    if (BuildConfig.LOCAL_MODE && recovery.localToken != null) {
                        Text("Código de demostración: ${recovery.localToken}. Vence en 15 minutos.",
                            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                    TextButton({ navigate(RutasNav.reset(Uri.encode(email.trim().lowercase()))) }) {
                        Text("Ingresar código de verificación")
                    }
                }
            }
        }
        TextButton({ navigate(RutasNav.LOGIN) }, Modifier.align(Alignment.CenterHorizontally)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Volver al inicio de sesión")
        }
    }
}
