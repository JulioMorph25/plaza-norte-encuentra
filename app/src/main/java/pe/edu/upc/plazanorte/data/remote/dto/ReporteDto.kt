package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class ReporteDto(val id: String, val ownerId: String, val item: DatosObjetoDto, val status: String, val createdAt: String) {
    fun toDomain() = Reporte(id, ownerId, item.toDomain(), EstadoReporte.valueOf(status), createdAt)
}
