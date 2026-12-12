package pe.edu.upc.plazanorte.presentation.screens.recuperacion
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class RecuperacionContrasenaViewModel(private val recuperar: RecuperarContrasena) : PantallaViewModel() {
    private val recuperacion = MutableStateFlow<Recuperacion?>(null)
    val state = combine(operacion, recuperacion) { op, respuesta -> RecuperacionContrasenaUiState(op.busy, op.error, respuesta) }.stateIn(viewModelScope, SharingStarted.Eagerly, RecuperacionContrasenaUiState())
    
    fun recover(email: String) {
        recuperacion.value = null
        action { recuperacion.value = recuperar(email) }
    }
    fun clearFeedback() {
        recuperacion.value = null
        dismissError()
    }
}
