package pe.edu.upc.plazanorte.presentation.screens.login
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class InicioSesionViewModel(private val iniciar: IniciarSesion, private val sesion: SesionPresentacion, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state = operacion.map { InicioSesionUiState(it.busy, it.error) }.stateIn(viewModelScope, SharingStarted.Eagerly, InicioSesionUiState())
    fun login(email: String, password: String) = action {
        sesion.iniciar(iniciar(email, password))
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.HOME, true))
    }
}
