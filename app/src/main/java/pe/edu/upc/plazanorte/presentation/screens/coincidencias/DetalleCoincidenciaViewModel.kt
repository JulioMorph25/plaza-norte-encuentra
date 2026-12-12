package pe.edu.upc.plazanorte.presentation.screens.coincidencias
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class DetalleCoincidenciaViewModel(private val sesion: SesionPresentacion) : PantallaViewModel() {
    
    val state = combine(sesion.state, operacion) { datos, op ->
        DetalleCoincidenciaUiState(datos.user, datos.snapshot, op.busy, op.error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DetalleCoincidenciaUiState(user = sesion.state.value.user, snapshot = sesion.state.value.snapshot))
    
}
