package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*

import pe.edu.upc.plazanorte.ui.theme.*

@Composable fun IndicadorEstado(status: EstadoReporte) {
    val bg = when (status) { EstadoReporte.REGISTERED -> Mist; EstadoReporte.IN_PROGRESS -> Color(0xFFFFF1D6); EstadoReporte.RECOVERED -> Color(0xFFD7F7E8); EstadoReporte.NOT_RECOVERED -> Color(0xFFE9EBF1) }
    Surface(color = bg, shape = RoundedCornerShape(20.dp)) { Text(status.label, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium) }
}
