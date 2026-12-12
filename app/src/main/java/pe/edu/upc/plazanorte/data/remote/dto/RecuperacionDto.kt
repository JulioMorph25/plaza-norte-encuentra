package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class RecuperacionDto(val success: Boolean, val data: Any? = null, val message: String, val timestamp: String) {
    fun toDomain() = Recuperacion(message, null)
}
