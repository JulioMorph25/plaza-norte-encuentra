package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class ObjetoEncontradoDto(val id: String, val item: DatosObjetoDto, val createdAt: String, val available: Boolean = true) {
    fun toDomain() = ObjetoEncontrado(id, item.toDomain(), createdAt, available)
}
