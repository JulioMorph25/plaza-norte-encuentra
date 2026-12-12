package pe.edu.upc.plazanorte.presentation.screens.sesion
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class SesionViewModel(private val sesion: SesionPresentacion, private val registrarDispositivo: RegistrarDispositivo, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state: StateFlow<SesionUiState> = combine(sesion.state, operacion) { datos: DatosSesion, op: EstadoOperacion ->
        SesionUiState(datos.user, datos.snapshot, op.busy, op.error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SesionUiState(user = sesion.state.value.user, snapshot = sesion.state.value.snapshot))
    val events = eventos.events
    fun refresh() = action { sesion.actualizar() }
    fun registerDevice(token: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try { registrarDispositivo(token) }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { eventos.enviar(EventoInterfaz.Mensaje("No se pudieron activar los avisos remotos. Puedes consultar tus coincidencias en Mis reportes.")) }
        }
    }
}
