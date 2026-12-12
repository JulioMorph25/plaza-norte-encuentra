package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*

import pe.edu.upc.plazanorte.ui.theme.*

@Composable fun Encabezado(title: String, subtitle: String = "") {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
