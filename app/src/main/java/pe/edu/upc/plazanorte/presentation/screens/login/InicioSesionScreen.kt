package pe.edu.upc.plazanorte.presentation.screens.login

import pe.edu.upc.plazanorte.presentation.navigation.RutasNav
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pe.edu.upc.plazanorte.BuildConfig
import pe.edu.upc.plazanorte.R
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*

import pe.edu.upc.plazanorte.presentation.common.*

import pe.edu.upc.plazanorte.ui.theme.*

@Composable fun InicioSesionScreen(state: InicioSesionUiState, vm: InicioSesionViewModel, navigate: (String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }; var password by rememberSaveable { mutableStateOf("") }
    var credencialesRechazadas by rememberSaveable { mutableStateOf(false) }
    var intentoInvalido by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.error) {
        if (state.error == "Correo o contraseña incorrectas") credencialesRechazadas = true
        if (state.error != null) {
            delay(4_000)
            vm.dismissError()
        }
    }
    Pagina {
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(R.drawable.icono_plaza_norte_encuentra), "Logo de Plaza Norte Encuentra", Modifier.size(96.dp))
            Text("Plaza Norte Encuentra", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Gestión de objetos perdidos y encontrados · C.C. Plaza Norte", textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Panel {
            Encabezado("Bienvenido de vuelta", "Ingresa tus credenciales para continuar.")
            CampoTexto("Correo electrónico", email, { email = it; credencialesRechazadas = false; vm.dismissError() },
                type = KeyboardType.Email, error = credencialesRechazadas || (intentoInvalido && !Reglas.email(email)), leadingIcon = Icons.Outlined.Email)
            CampoTexto("Contraseña", password, { password = it; credencialesRechazadas = false; vm.dismissError() },
                password = true, error = credencialesRechazadas || (intentoInvalido && password.isBlank()), leadingIcon = Icons.Outlined.Lock)
            TextButton({ navigate(RutasNav.RECOVER) }, Modifier.align(Alignment.End)) { Text("¿Olvidaste tu contraseña?") }
            Button({ intentoInvalido = true; credencialesRechazadas = false; vm.login(email, password) }, Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !state.busy,
                shape = RoundedCornerShape(12.dp)) {
                Text(if (state.busy) "Ingresando…" else "Iniciar sesión")
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Outlined.ArrowForward, null, Modifier.size(18.dp))
            }
            state.error?.let { AvisoFormulario(it) }
            Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(10.dp), shadowElevation = 3.dp) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.VerifiedUser, null, tint = Color(0xFF286E65))
                    Spacer(Modifier.width(10.dp))
                    Text("Acceso unificado para visitantes y personal autorizado de Plaza Norte.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("¿Aún no tienes cuenta?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton({ navigate(RutasNav.REGISTER) }) { Text("Crear cuenta", fontWeight = FontWeight.SemiBold) }
        }
        if (BuildConfig.LOCAL_MODE) Panel {
            Text("Demostración local", fontWeight = FontWeight.Bold)
            Text("Los datos se guardan en este dispositivo. Usa cuentas de prueba.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton({ email = "visitante@demo.pe"; password = "Visitante123" }, Modifier.fillMaxWidth()) { Text("Completar acceso de visitante") }
            OutlinedButton({ email = "personal@demo.pe"; password = "Personal123" }, Modifier.fillMaxWidth()) { Text("Completar acceso del personal") }
        }
        Surface(color = Color(0xFFE9EEFF), shape = RoundedCornerShape(12.dp), shadowElevation = 3.dp) {
            Text("Proyecto académico independiente para la gestión y seguimiento de objetos perdidos y encontrados en Plaza Norte.",
                Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}
