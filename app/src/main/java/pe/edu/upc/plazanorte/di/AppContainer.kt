package pe.edu.upc.plazanorte.di
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pe.edu.upc.plazanorte.BuildConfig
import pe.edu.upc.plazanorte.data.local.AlmacenArchivoCifrado
import pe.edu.upc.plazanorte.data.repository.*
import pe.edu.upc.plazanorte.data.remote.api.SesionRemota
import pe.edu.upc.plazanorte.domain.repository.RepositorioPlaza
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.presentation.common.SesionPresentacion
import pe.edu.upc.plazanorte.presentation.event.BusEventosInterfaz
import pe.edu.upc.plazanorte.presentation.screens.login.InicioSesionViewModel
import pe.edu.upc.plazanorte.presentation.screens.registro.RegistroVisitanteViewModel
import pe.edu.upc.plazanorte.presentation.screens.recuperacion.RecuperacionContrasenaViewModel
import pe.edu.upc.plazanorte.presentation.screens.recuperacion.RestablecerContrasenaViewModel
import pe.edu.upc.plazanorte.presentation.screens.inicio.InicioViewModel
import pe.edu.upc.plazanorte.presentation.screens.reportes.ReportesViewModel
import pe.edu.upc.plazanorte.presentation.screens.reportes.DetalleReporteViewModel
import pe.edu.upc.plazanorte.presentation.screens.formulario.FormularioObjetoViewModel
import pe.edu.upc.plazanorte.presentation.screens.coincidencias.CoincidenciasViewModel
import pe.edu.upc.plazanorte.presentation.screens.coincidencias.DetalleCoincidenciaViewModel
import pe.edu.upc.plazanorte.presentation.screens.notificaciones.NotificacionesViewModel
import pe.edu.upc.plazanorte.presentation.screens.perfil.PerfilViewModel
import pe.edu.upc.plazanorte.presentation.screens.perfil.CambioContrasenaViewModel
import pe.edu.upc.plazanorte.presentation.screens.sesion.SesionViewModel

/** Inyección manual por constructor; la factoría respeta el propietario de cada ViewModel. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val sesionRemota by lazy { SesionRemota() }
    private val red by lazy { ModuloRed(BuildConfig.API_BASE_URL, sesionRemota) }
    val repository: RepositorioPlaza by lazy {
        if (BuildConfig.LOCAL_MODE) RepositorioPlazaLocal(AlmacenArchivoCifrado(appContext))
        else RepositorioPlazaRemoto(red.api, red.clienteFotos, sesionRemota)
    }
    private val sesion by lazy { SesionPresentacion(CargarReportes(repository)) }
    private val eventos = BusEventosInterfaz()
    val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return when (modelClass) {
                InicioSesionViewModel::class.java -> InicioSesionViewModel(IniciarSesion(repository), sesion, eventos)
                RegistroVisitanteViewModel::class.java -> RegistroVisitanteViewModel(RegistrarVisitante(repository), eventos)
                RecuperacionContrasenaViewModel::class.java -> RecuperacionContrasenaViewModel(RecuperarContrasena(repository))
                RestablecerContrasenaViewModel::class.java -> RestablecerContrasenaViewModel(RestablecerContrasena(repository), sesion, eventos)
                InicioViewModel::class.java -> InicioViewModel(sesion)
                ReportesViewModel::class.java -> ReportesViewModel(sesion)
                DetalleReporteViewModel::class.java -> DetalleReporteViewModel(CambiarEstadoReporte(repository), sesion, eventos)
                FormularioObjetoViewModel::class.java -> FormularioObjetoViewModel(GuardarReportePerdido(repository), RegistrarObjetoEncontrado(repository), sesion, eventos)
                CoincidenciasViewModel::class.java -> CoincidenciasViewModel(sesion)
                DetalleCoincidenciaViewModel::class.java -> DetalleCoincidenciaViewModel(sesion)
                NotificacionesViewModel::class.java -> NotificacionesViewModel(MarcarNotificacionLeida(repository), sesion, eventos)
                PerfilViewModel::class.java -> PerfilViewModel(CerrarSesion(repository), ActualizarPerfil(repository), sesion, eventos)
                CambioContrasenaViewModel::class.java -> CambioContrasenaViewModel(RecuperarContrasena(repository), RestablecerContrasena(repository), sesion, eventos)
                SesionViewModel::class.java -> SesionViewModel(sesion, RegistrarDispositivo(repository), eventos)
                else -> error("ViewModel no registrado: $modelClass")
            } as T
        }
    }
}
