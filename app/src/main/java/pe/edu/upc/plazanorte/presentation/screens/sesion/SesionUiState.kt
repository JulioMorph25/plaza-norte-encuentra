package pe.edu.upc.plazanorte.presentation.screens.sesion

import pe.edu.upc.plazanorte.domain.model.ResumenDatos
import pe.edu.upc.plazanorte.domain.model.Usuario

data class SesionUiState(
    val user: Usuario? = null,
    val snapshot: ResumenDatos = ResumenDatos(),
    val busy: Boolean = false,
    val error: String? = null
)
