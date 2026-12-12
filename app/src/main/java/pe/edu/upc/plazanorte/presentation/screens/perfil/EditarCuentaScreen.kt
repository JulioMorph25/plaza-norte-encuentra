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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.presentation.common.AvisoFormulario
import pe.edu.upc.plazanorte.presentation.common.Pagina
import pe.edu.upc.plazanorte.presentation.common.coloresCampo
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

@Composable
fun EditarCuentaScreen(state: PerfilUiState, vm: PerfilViewModel, navigate: (String) -> Unit, back: () -> Unit) {
    val user = state.user ?: return
    var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
    var phone by rememberSaveable(user.id) { mutableStateOf(user.phone.filter(Char::isDigit).takeLast(9)) }
    var attempted by rememberSaveable(user.id) { mutableStateOf(false) }
    val invalidName = attempted && name.trim().split(Regex("\\s+")).size < 2
    val invalidPhone = attempted && !phone.matches(Regex("9[0-9]{8}"))
    Pagina {
        Text("Actualiza tu nombre o teléfono. Tu DNI y correo electrónico son de solo lectura.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("DNI  ·  Solo lectura", style = MaterialTheme.typography.labelMedium)
                Surface(color = Color(0xFFEFF2FF), shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Badge, null, Modifier.size(19.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(user.dni, Modifier.weight(1f))
                        Icon(Icons.Outlined.Lock, null, Modifier.size(17.dp))
                    }
                }
                Text("Correo electrónico  ·  Solo lectura", style = MaterialTheme.typography.labelMedium)
                Surface(color = Color(0xFFEFF2FF), shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Email, null, Modifier.size(19.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(user.email, Modifier.weight(1f))
                        Icon(Icons.Outlined.Lock, null, Modifier.size(17.dp))
                    }
                }
                Text("Nombre completo", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(name, { name = it.take(120) }, Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Outlined.PersonOutline, null,
                        tint = if (invalidName) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
                    isError = invalidName, singleLine = true, shape = RoundedCornerShape(10.dp), colors = coloresCampo())
                Text("Teléfono", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(phone, { phone = it.filter(Char::isDigit).take(9) }, Modifier.fillMaxWidth(),
                    prefix = { Text("+51") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    leadingIcon = { Icon(Icons.Outlined.Phone, null,
                        tint = if (invalidPhone) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
                    isError = invalidPhone, singleLine = true, shape = RoundedCornerShape(10.dp), colors = coloresCampo())
                if (attempted && (invalidName || invalidPhone))
                    AvisoFormulario("Ingresa nombres y apellidos y un celular de nueve dígitos que empiece por 9.")
                Button({
                    attempted = true
                    if (name.trim().split(Regex("\\s+")).size >= 2 && phone.matches(Regex("9[0-9]{8}")))
                        vm.update(name, phone)
                }, Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !state.busy,
                    shape = RoundedCornerShape(10.dp)) { Text(if (state.busy) "Guardando…" else "Guardar cambios") }
            }
        }
        Card(onClick = { navigate(RutasNav.CHANGE_PASSWORD) },
            colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Lock, null, tint = Color(0xFF0759A6))
                Column(Modifier.weight(1f)) {
                    Text("Cambiar contraseña", style = MaterialTheme.typography.labelLarge)
                    Text("Te enviaremos un código al correo registrado para confirmar el cambio.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Outlined.ChevronRight, null)
            }
        }
        TextButton(back, Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}
