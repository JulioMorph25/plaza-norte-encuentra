package pe.edu.upc.plazanorte.presentation.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.usecase.CargarReportes

data class DatosSesion(val user: Usuario? = null, val snapshot: ResumenDatos = ResumenDatos())

/** Comparte datos de sesión, nunca el estado de carga/error de una pantalla. */
class SesionPresentacion(private val cargar: CargarReportes) {
    private val mutable = MutableStateFlow(DatosSesion())
    val state = mutable.asStateFlow()
    suspend fun iniciar(user: Usuario) {
        val datos = cargar()
        mutable.value = DatosSesion(user, datos)
    }
    suspend fun actualizar() {
        val usuario = state.value.user ?: return
        val datos = cargar()
        if (state.value.user == usuario) mutable.value = DatosSesion(usuario, datos)
    }
    fun cerrar() { mutable.value = DatosSesion() }
    fun actualizarUsuario(user: Usuario) {
        if (state.value.user?.id == user.id) mutable.value = state.value.copy(user = user)
    }
}
