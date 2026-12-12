package pe.edu.upc.plazanorte.presentation.screens.perfil
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class PerfilViewModel(private val cerrar: CerrarSesion, private val actualizar: ActualizarPerfil,
    private val sesion: SesionPresentacion, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state = combine(sesion.state, operacion) { datos, op ->
        PerfilUiState(datos.user, datos.snapshot, op.busy, op.error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, PerfilUiState(user = sesion.state.value.user, snapshot = sesion.state.value.snapshot))
    fun logout() = action {
        try { cerrar() } finally {
            sesion.cerrar()
            eventos.enviar(EventoInterfaz.Navegar(RutasNav.LOGIN, true))
        }
    }
    fun update(name: String, phone: String) = action {
        val user = actualizar(name, phone)
        sesion.actualizarUsuario(user)
        eventos.enviar(EventoInterfaz.PerfilActualizado)
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.PROFILE))
    }
}
