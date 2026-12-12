package pe.edu.upc.plazanorte.presentation.screens.perfil

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.Recuperacion
import pe.edu.upc.plazanorte.domain.usecase.RecuperarContrasena
import pe.edu.upc.plazanorte.domain.usecase.RestablecerContrasena
import pe.edu.upc.plazanorte.presentation.common.PantallaViewModel
import pe.edu.upc.plazanorte.presentation.common.SesionPresentacion
import pe.edu.upc.plazanorte.presentation.event.BusEventosInterfaz
import pe.edu.upc.plazanorte.presentation.event.EventoInterfaz
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

data class CambioContrasenaUiState(val busy: Boolean = false, val error: String? = null,
    val recovery: Recuperacion? = null)

class CambioContrasenaViewModel(private val recuperar: RecuperarContrasena,
    private val restablecer: RestablecerContrasena, private val sesion: SesionPresentacion,
    private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    private val recovery = MutableStateFlow<Recuperacion?>(null)
    val state = combine(operacion, recovery) { op, result ->
        CambioContrasenaUiState(op.busy, op.error, result)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CambioContrasenaUiState())

    fun sendCode(email: String) {
        action { recovery.value = recuperar(email) }
    }

    fun change(email: String, code: String, password: String) = action {
        restablecer("$email|$code", password)
        sesion.cerrar()
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.LOGIN, true))
        eventos.enviar(EventoInterfaz.ContrasenaRestablecida)
    }
}
