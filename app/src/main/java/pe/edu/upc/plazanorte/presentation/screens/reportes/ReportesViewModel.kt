package pe.edu.upc.plazanorte.presentation.screens.reportes
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class ReportesViewModel(private val sesion: SesionPresentacion) : PantallaViewModel() {
    
    val state = combine(sesion.state, operacion) { datos, op ->
        ReportesUiState(datos.user, datos.snapshot, op.busy, op.error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReportesUiState(user = sesion.state.value.user, snapshot = sesion.state.value.snapshot))
    
}
