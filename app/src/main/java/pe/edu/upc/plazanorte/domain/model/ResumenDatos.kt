package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

data class ResumenDatos(val reports: List<Reporte> = emptyList(), val found: List<ObjetoEncontrado> = emptyList(), val matches: List<Coincidencia> = emptyList(), val notices: List<Notificacion> = emptyList())
