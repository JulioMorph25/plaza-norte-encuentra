package pe.edu.upc.plazanorte.presentation.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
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
import pe.edu.upc.plazanorte.BuildConfig
import pe.edu.upc.plazanorte.presentation.common.AvisoFormulario
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.common.coloresCampo

@Composable
fun CambiarContrasenaCuentaScreen(email: String, state: CambioContrasenaUiState,
    vm: CambioContrasenaViewModel, back: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(email) { vm.sendCode(email) }
    val codeError = attempted && code.length != 6
    val passwordError = attempted && (password.length < 8 || password.none(Char::isLetter) || password.none(Char::isDigit))
    val confirmError = attempted && confirm != password
    Pagina {
        Text(when {
            state.recovery != null -> "Hemos enviado un código de verificación a tu correo registrado ($email) para confirmar el cambio de contraseña."
            state.busy -> "Enviando un código de verificación a $email…"
            else -> "Enviaremos un código de verificación a tu correo registrado ($email)."
        }, style = MaterialTheme.typography.bodyMedium)
        if (state.error != null) AvisoFormulario(state.error)
        if (state.recovery == null) {
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            else Button({ vm.sendCode(email) }, Modifier.fillMaxWidth()) { Text("Intentar de nuevo") }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(13.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Código de verificación", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(code, { code = it.filter(Char::isDigit).take(6); vm.dismissError() },
                        Modifier.fillMaxWidth(), placeholder = { Text("Ingresa el código de 6 dígitos") },
                        leadingIcon = { Icon(Icons.Outlined.Shield, null,
                            tint = if (codeError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true, isError = codeError, shape = RoundedCornerShape(10.dp),
                        colors = coloresCampo())
                    if (BuildConfig.LOCAL_MODE && state.recovery.localToken != null)
                        Text("Código de demostración: ${state.recovery.localToken}",
                            style = MaterialTheme.typography.bodySmall)
                    TextButton({ vm.sendCode(email) }, Modifier.align(Alignment.End), enabled = !state.busy) {
                        Text("¿No recibiste el código? Reenviar código")
                    }
                    Text("Nueva contraseña", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(password, { password = it; vm.dismissError() }, Modifier.fillMaxWidth(),
                        placeholder = { Text("Crea una nueva contraseña") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, null,
                            tint = if (passwordError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingIcon = { IconButton({ showPassword = !showPassword }) {
                            Icon(if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                "Mostrar u ocultar contraseña") } },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true,
                        isError = passwordError, shape = RoundedCornerShape(10.dp), colors = coloresCampo())
                    Text("ⓘ  Mínimo 8 caracteres, incluye letras y números.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Confirmar nueva contraseña", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(confirm, { confirm = it; vm.dismissError() }, Modifier.fillMaxWidth(),
                        placeholder = { Text("Repite la nueva contraseña") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, null,
                            tint = if (confirmError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingIcon = { IconButton({ showConfirm = !showConfirm }) {
                            Icon(if (showConfirm) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                "Mostrar u ocultar confirmación") } },
                        visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true,
                        isError = confirmError, shape = RoundedCornerShape(10.dp), colors = coloresCampo())
                    if (codeError || passwordError || confirmError)
                        AvisoFormulario(when {
                            codeError -> "Ingresa el código de seis dígitos."
                            passwordError -> "La contraseña debe tener al menos 8 caracteres, letras y números."
                            else -> "Las contraseñas no coinciden."
                        })
                    Button({
                        attempted = true
                        if (code.length == 6 && password.length >= 8 &&
                            password.any(Char::isLetter) && password.any(Char::isDigit) && confirm == password)
                            vm.change(email, code, password)
                    }, Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !state.busy,
                        shape = RoundedCornerShape(10.dp)) {
                        Text(if (state.busy) "Actualizando…" else "Actualizar contraseña", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        TextButton(back, Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}
