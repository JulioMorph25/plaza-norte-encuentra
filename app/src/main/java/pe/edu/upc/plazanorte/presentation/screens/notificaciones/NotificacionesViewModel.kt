package pe.edu.upc.plazanorte.presentation.screens.notificaciones
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class NotificacionesViewModel(private val marcar: MarcarNotificacionLeida, private val sesion: SesionPresentacion, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state = combine(sesion.state, operacion) { datos, op ->
        NotificacionesUiState(datos.user, datos.snapshot, op.busy, op.error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, NotificacionesUiState(user = sesion.state.value.user, snapshot = sesion.state.value.snapshot))
    fun read(notice: Notificacion) = action {
        marcar(notice.id); sesion.actualizar()
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.match(notice.reportId, notice.foundId)))
    }
}
