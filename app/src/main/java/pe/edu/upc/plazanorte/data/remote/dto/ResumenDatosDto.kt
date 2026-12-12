package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class ResumenDatosDto(val reports: List<ReporteDto> = emptyList(), val found: List<ObjetoEncontradoDto> = emptyList(), val matches: List<CoincidenciaDto> = emptyList(), val notices: List<NotificacionDto> = emptyList()) {
    fun toDomain() = ResumenDatos(reports.map { it.toDomain() }, found.map { it.toDomain() }, matches.map { it.toDomain() }, notices.map { it.toDomain() })
}
