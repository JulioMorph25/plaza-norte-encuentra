package pe.edu.upc.plazanorte.presentation.event

sealed interface EventoInterfaz {
    data class Navegar(val route: String, val clear: Boolean = false) : EventoInterfaz
    data class Mensaje(val text: String) : EventoInterfaz
    data object ContrasenaRestablecida : EventoInterfaz
    data object ReporteRegistrado : EventoInterfaz
    data object CuentaCreada : EventoInterfaz
    data object ReporteActualizado : EventoInterfaz
    data object PerfilActualizado : EventoInterfaz
    data object HallazgoRegistrado : EventoInterfaz
    data class EstadoReporteActualizado(val estado: String) : EventoInterfaz
}
