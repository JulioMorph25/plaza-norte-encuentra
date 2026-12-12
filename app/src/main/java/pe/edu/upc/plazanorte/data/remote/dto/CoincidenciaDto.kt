package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class CoincidenciaDto(val reportId: String, val foundId: String) {
    fun toDomain() = Coincidencia(reportId, foundId)
}
