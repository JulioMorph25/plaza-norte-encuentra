package pe.edu.upc.plazanorte.presentation.screens.recuperacion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pe.edu.upc.plazanorte.presentation.common.AvisoFormulario
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.common.coloresCampo
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

@Composable
fun RestablecerContrasenaScreen(email: String, state: RestablecerContrasenaUiState, vm: RestablecerContrasenaViewModel, navigate: (String) -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var intentoGuardar by rememberSaveable { mutableStateOf(false) }
    var codigoRechazado by rememberSaveable { mutableStateOf(false) }
    var verPassword by rememberSaveable { mutableStateOf(false) }
    var verConfirm by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.error) {
        if (state.error != null) {
            if (state.error.contains("ódigo", ignoreCase = true)) codigoRechazado = true
            delay(4_000)
            vm.dismissError()
        }
    }
    val claveValida = password.length >= 8 && password.any(Char::isLetter) && password.any(Char::isDigit)
    val codigoInvalido = codigoRechazado || (intentoGuardar && code.length != 6)
    val claveInvalida = intentoGuardar && !claveValida
    val confirmacionInvalida = (intentoGuardar || confirm.isNotBlank()) && confirm != password

    Pagina {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(Modifier.size(38.dp), color = Color(0xFFDDE8FF), shape = RoundedCornerShape(10.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.History, null, Modifier.size(22.dp), tint = Color(0xFF1462A9))
                    }
                }
                Text("Crea una nueva contraseña", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Ingresa el código de seis dígitos enviado a tu correo. El código vence en 15 minutos.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Text("Código de verificación", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(code, { code = it.filter(Char::isDigit).take(6); codigoRechazado = false; vm.dismissError() },
                    Modifier.fillMaxWidth(), placeholder = { Text("000000") }, singleLine = true,
                    isError = codigoInvalido, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(10.dp), colors = coloresCampo())
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("¿No recibiste el código?", style = MaterialTheme.typography.bodySmall)
                    TextButton({ navigate(RutasNav.RECOVER) }) { Text("Reenviar código") }
                }

                Text("Nueva contraseña", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(password, { password = it; vm.dismissError() }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Ingresa tu nueva contraseña") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Lock, null) }, isError = claveInvalida,
                    visualTransformation = if (verPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(10.dp),
                    colors = coloresCampo(),
                    trailingIcon = { IconButton({ verPassword = !verPassword }) {
                        Icon(if (verPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Mostrar u ocultar contraseña")
                    } })
                Text("Confirmar contraseña", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(confirm, { confirm = it; vm.dismissError() }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Repite tu nueva contraseña") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Lock, null) }, isError = confirmacionInvalida,
                    visualTransformation = if (verConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(10.dp),
                    colors = coloresCampo(),
                    trailingIcon = { IconButton({ verConfirm = !verConfirm }) {
                        Icon(if (verConfirm) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Mostrar u ocultar confirmación")
                    } })
                Button({
                    intentoGuardar = true
                    if (code.length == 6 && claveValida && confirm == password && !state.busy) vm.reset(email, code, password)
                }, Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !state.busy, shape = RoundedCornerShape(10.dp)) {
                    Text(if (state.busy) "Guardando…" else "Guardar nueva contraseña")
                }
                if (codigoInvalido || claveInvalida || confirmacionInvalida || state.error != null) {
                    HorizontalDivider(Modifier.padding(top = 5.dp))
                    Text("Mensajes de validación", style = MaterialTheme.typography.labelMedium)
                    if (intentoGuardar && code.length != 6 && state.error == null) AvisoFormulario("Verifica que el código tenga 6 dígitos e inténtalo nuevamente.")
                    if (claveInvalida) AvisoFormulario("La contraseña debe tener al menos 8 caracteres, letras y números.")
                    if (confirmacionInvalida) AvisoFormulario("Las contraseñas no coinciden.")
                    state.error?.let { AvisoFormulario(it) }
                }
            }
        }
    }
}
