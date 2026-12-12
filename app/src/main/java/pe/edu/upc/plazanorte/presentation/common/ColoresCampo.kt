package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun coloresCampo(container: Color = Color.Transparent): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color(0xFF17191D),
    unfocusedTextColor = Color(0xFF17191D),
    errorTextColor = Color(0xFF17191D),
    focusedBorderColor = Color(0xFF17191D),
    unfocusedBorderColor = Color(0xFF17191D),
    focusedPlaceholderColor = Color(0xFF9299A6),
    unfocusedPlaceholderColor = Color(0xFF9299A6),
    focusedContainerColor = container,
    unfocusedContainerColor = container,
    errorContainerColor = container
)
