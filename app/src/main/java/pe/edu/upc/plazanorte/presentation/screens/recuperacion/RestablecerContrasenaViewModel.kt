package pe.edu.upc.plazanorte.presentation.screens.recuperacion
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class RestablecerContrasenaViewModel(private val restablecer: RestablecerContrasena, private val sesion: SesionPresentacion, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state = operacion.map { RestablecerContrasenaUiState(it.busy, it.error) }.stateIn(viewModelScope, SharingStarted.Eagerly, RestablecerContrasenaUiState())
    fun reset(email: String, code: String, password: String) = action {
        restablecer("$email|$code", password); sesion.cerrar()
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.LOGIN, true))
        eventos.enviar(EventoInterfaz.ContrasenaRestablecida)
    }
}
