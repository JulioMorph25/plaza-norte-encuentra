package pe.edu.upc.plazanorte.presentation.screens.formulario
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.event.*
import pe.edu.upc.plazanorte.presentation.navigation.RutasNav

class FormularioObjetoViewModel(private val guardar: GuardarReportePerdido, private val registrar: RegistrarObjetoEncontrado, private val sesion: SesionPresentacion, private val eventos: BusEventosInterfaz) : PantallaViewModel() {
    
    val state = combine(sesion.state, operacion) { datos, op ->
        FormularioObjetoUiState(datos.user, datos.snapshot, op.busy, op.error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, FormularioObjetoUiState(user = sesion.state.value.user, snapshot = sesion.state.value.snapshot))
    fun saveLost(id: String?, draft: DatosObjeto) = action {
        val reporte = guardar(id, draft); sesion.actualizar()
        if (id == null) eventos.enviar(EventoInterfaz.ReporteRegistrado)
        else eventos.enviar(EventoInterfaz.ReporteActualizado)
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.report(reporte.id)))
    }
    fun saveFound(draft: DatosObjeto) = action {
        registrar(draft); sesion.actualizar()
        eventos.enviar(EventoInterfaz.HallazgoRegistrado)
        eventos.enviar(EventoInterfaz.Navegar(RutasNav.FOUND_LIST))
    }
}
