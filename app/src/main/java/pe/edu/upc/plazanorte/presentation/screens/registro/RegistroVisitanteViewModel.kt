package pe.edu.upc.plazanorte.presentation.screens.registro
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class RegistroVisitanteViewModel(private val registrar: RegistrarVisitante, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state = operacion.map { RegistroVisitanteUiState(it.busy, it.error) }.stateIn(viewModelScope, SharingStarted.Eagerly, RegistroVisitanteUiState())
    fun register(input: RegistroVisitante) = action {
        registrar(input)
        eventos.enviar(EventoInterfaz.CuentaCreada)
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.LOGIN, true))
    }
}
