package pe.edu.upc.plazanorte.presentation.screens.registro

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.RegistroVisitante
import pe.edu.upc.plazanorte.domain.validation.Reglas
import pe.edu.upc.plazanorte.presentation.common.AvisoFormulario
import pe.edu.upc.plazanorte.presentation.common.coloresCampo
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

@Composable
fun RegistroVisitanteScreen(state: RegistroVisitanteUiState, vm: RegistroVisitanteViewModel, navigate: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var dni by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var validationMessage by rememberSaveable { mutableStateOf("") }
    val nameError = attempted && name.trim().split(Regex("\\s+")).size < 2
    val dniError = attempted && dni.length != 8
    val emailError = (email.isNotBlank() || attempted) && !Reglas.email(email)
    val passwordError = attempted && (password.length < 8 || password.none(Char::isLetter) || password.none(Char::isDigit))
    val confirmError = attempted && confirmPassword != password
    val phoneError = attempted && !phone.matches(Regex("9[0-9]{8}"))
    val strength = listOf(password.length >= 8, password.any(Char::isLetter) && password.any(Char::isDigit),
        password.length >= 12 && password.any { !it.isLetterOrDigit() }).count { it }

    Pagina {
        Surface(color = Color(0xFFE1EDF7), shape = RoundedCornerShape(50.dp)) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(Icons.Outlined.Badge, null, Modifier.size(17.dp), tint = Color(0xFF07549A))
                Text("NUEVO REGISTRO", style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF4B6478), fontWeight = FontWeight.Bold)
            }
        }
        Text("Registro de visitante", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Crea tu cuenta para registrar reportes y hacer seguimiento en tiempo real de tus pertenencias extraviadas en Plaza Norte.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            CampoRegistro("NOMBRES Y APELLIDOS", name, { name = it }, "Juan Carlos Pérez Morales",
                Icons.Outlined.PersonOutline, error = nameError)
            Text("Tal como figura en tu documento oficial", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 14.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            CampoRegistro("DOCUMENTO DE IDENTIDAD (DNI)", dni, { dni = it.filter(Char::isDigit).take(8) },
                "72458912", Icons.Outlined.Badge, KeyboardType.Number, error = dniError)
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Requerido para el recojo de objetos", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${dni.length}/8", style = MaterialTheme.typography.labelMedium,
                    color = if (dni.length == 8) Color(0xFF18735B) else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            CampoRegistro("CORREO ELECTRÓNICO", email, { email = it }, "juan.perez@correo.com",
                Icons.Outlined.Email, KeyboardType.Email, error = emailError)
            if (emailError) Text("ⓘ  Por favor, ingresa un correo electrónico válido.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 14.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            CampoRegistro("CONTRASEÑA", password, { password = it }, "Mínimo 8 caracteres",
                Icons.Outlined.Lock, KeyboardType.Password, error = passwordError, password = true)
            if (password.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { index ->
                        Surface(Modifier.weight(1f).height(4.dp), shape = RoundedCornerShape(4.dp),
                            color = if (index < strength) Color(0xFF16765B) else Color(0xFFD0D5DE)) {}
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(when (strength) { 3 -> "Segura"; 2 -> "Aceptable"; else -> "Débil" },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (strength >= 2) Color(0xFF16765B) else MaterialTheme.colorScheme.error)
                }
            }
            if (passwordError) Text("Usa al menos 8 caracteres, letras y números.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 14.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            CampoRegistro("REPETIR CONTRASEÑA", confirmPassword, { confirmPassword = it }, "Repite tu contraseña",
                Icons.Outlined.Lock, KeyboardType.Password, error = confirmError, password = true)
            if (confirmError) Text("Las contraseñas no coinciden.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 14.dp))
        }
        CampoRegistro("NÚMERO DE CELULAR", phone, { phone = it.filter(Char::isDigit).take(9) }, "987 654 321",
            Icons.Outlined.PhoneAndroid, KeyboardType.Phone, error = phoneError, prefix = "+51")
        }

        if (attempted && validationMessage.isNotBlank()) AvisoFormulario(validationMessage)
        Button({
            attempted = true
            val input = RegistroVisitante(name.trim(), dni, email.trim(), password, "+51$phone")
            val result = runCatching { Reglas.registration(input) }
            validationMessage = if (result.isSuccess && confirmPassword != password) "Las contraseñas no coinciden."
                else result.exceptionOrNull()?.message.orEmpty()
            if (result.isSuccess && confirmPassword == password) vm.register(input)
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), enabled = !state.busy,
            shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Outlined.HowToReg, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (state.busy) "Creando cuenta…" else "Crear cuenta", fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("¿Ya tienes una cuenta?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton({ navigate(RutasNav.LOGIN) }) { Text("Iniciar sesión") }
        }
    }
}

@Composable
private fun CampoRegistro(label: String, value: String, change: (String) -> Unit, example: String,
    icon: ImageVector, keyboardType: KeyboardType = KeyboardType.Text, error: Boolean = false,
    password: Boolean = false, prefix: String? = null) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val errorColor = MaterialTheme.colorScheme.error
    OutlinedTextField(value, change, modifier = Modifier.fillMaxWidth(),
        label = { Text(buildAnnotatedString {
            append(label)
            withStyle(SpanStyle(color = errorColor)) { append(" *") }
        }, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) },
        placeholder = { Text("Ej.: $example") }, singleLine = true, isError = error,
        prefix = if (prefix == null) null else {{ Text(prefix) }},
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = {
            if (password) IconButton({ visible = !visible }) {
                Icon(if (visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                    tint = if (error) errorColor else MaterialTheme.colorScheme.onSurfaceVariant)
            } else Icon(icon, null, tint = if (error) errorColor else MaterialTheme.colorScheme.onSurfaceVariant)
        }, shape = RoundedCornerShape(14.dp), colors = coloresCampo())
}
