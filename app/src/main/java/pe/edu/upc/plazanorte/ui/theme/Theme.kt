package pe.edu.upc.plazanorte.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable fun PlazaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, onPrimary = Color.White, secondary = Color(0xFF006C5B), background = Color(0xFFF7F8FD), surface = Color.White, onSurface = Ink, surfaceVariant = Mist, onSurfaceVariant = Ink), shapes = Shapes(medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp)), content = content)
}
