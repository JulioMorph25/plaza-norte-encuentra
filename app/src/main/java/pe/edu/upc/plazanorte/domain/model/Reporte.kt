package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

data class Reporte(val id: String, val ownerId: String, val item: DatosObjeto, val status: EstadoReporte, val createdAt: String, val version: Int = 1)
