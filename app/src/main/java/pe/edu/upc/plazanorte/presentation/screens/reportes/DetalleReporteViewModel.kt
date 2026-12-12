package pe.edu.upc.plazanorte.presentation.screens.reportes
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class DetalleReporteViewModel(private val cambiar: CambiarEstadoReporte, private val sesion: SesionPresentacion, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state = combine(sesion.state, operacion) { datos, op ->
        DetalleReporteUiState(datos.user, datos.snapshot, op.busy, op.error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DetalleReporteUiState(user = sesion.state.value.user, snapshot = sesion.state.value.snapshot))
    fun status(id: String, status: EstadoReporte, verified: Boolean, foundId: String?) = action {
        cambiar(id, status, verified, foundId); sesion.actualizar()
        eventos.enviar(EventoInterfaz.EstadoReporteActualizado(status.label))
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.REPORTS))
    }
}
