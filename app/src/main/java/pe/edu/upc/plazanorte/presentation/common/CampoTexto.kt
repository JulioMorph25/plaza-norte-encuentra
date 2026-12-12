package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*

import pe.edu.upc.plazanorte.ui.theme.*

@Composable fun CampoTexto(label: String, value: String, change: (String) -> Unit, password: Boolean = false, type: KeyboardType = KeyboardType.Text, multiline: Boolean = false, error: Boolean = false, help: String? = null, leadingIcon: ImageVector? = null) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val errorColor = MaterialTheme.colorScheme.error
    OutlinedTextField(value, change, Modifier.fillMaxWidth(), label = {
        Text(buildAnnotatedString {
            append(label.removeSuffix(" *"))
            if (label.endsWith(" *")) withStyle(SpanStyle(color = errorColor)) { append(" *") }
        })
    }, singleLine = !multiline, minLines = 1, colors = coloresCampo(),
        visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else type), isError = error,
        leadingIcon = if (leadingIcon == null) null else {{ Icon(leadingIcon, null, tint = if (error) errorColor else MaterialTheme.colorScheme.onSurfaceVariant) }},
        supportingText = if (help != null) {{ Text(help) }} else null,
        trailingIcon = if (password) {{ IconButton({ visible = !visible }) { Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, if (visible) "Ocultar contraseña" else "Mostrar contraseña") } }} else null)
}
