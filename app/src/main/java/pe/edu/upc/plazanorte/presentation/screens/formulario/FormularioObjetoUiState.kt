package pe.edu.upc.plazanorte.presentation.screens.formulario
import pe.edu.upc.plazanorte.domain.model.*
data class FormularioObjetoUiState(val user: Usuario? = null, val snapshot: ResumenDatos = ResumenDatos(), val busy: Boolean = false, val error: String? = null)
