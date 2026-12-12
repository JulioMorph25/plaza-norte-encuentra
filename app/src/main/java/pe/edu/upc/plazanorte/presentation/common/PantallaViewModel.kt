package pe.edu.upc.plazanorte.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.validation.ErrorValidacion

data class EstadoOperacion(val busy: Boolean = false, val error: String? = null)

/** Solo comparte el manejo técnico de carga y errores, sin acciones de negocio. */
abstract class PantallaViewModel : ViewModel() {
    protected val operacion = MutableStateFlow(EstadoOperacion())
    val operation = operacion.asStateFlow()
    protected fun action(block: suspend () -> Unit) {
        if (operacion.value.busy) return
        operacion.value = EstadoOperacion(busy = true)
        viewModelScope.launch {
            try { withContext(Dispatchers.IO) { block() } }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                operacion.update { it.copy(error = (e as? ErrorValidacion)?.message
                    ?: "No se pudo completar la operación. Inténtalo nuevamente.") }
            }
            finally { operacion.update { it.copy(busy = false) } }
        }
    }
    fun dismissError() { operacion.update { it.copy(error = null) } }
}
