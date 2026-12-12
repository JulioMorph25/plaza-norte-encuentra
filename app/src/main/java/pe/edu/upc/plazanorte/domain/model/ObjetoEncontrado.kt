package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

data class ObjetoEncontrado(val id: String, val item: DatosObjeto, val createdAt: String, val available: Boolean = true)
