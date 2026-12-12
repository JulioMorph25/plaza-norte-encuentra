package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

data class Notificacion(val id: String, val ownerId: String, val reportId: String, val foundId: String, val title: String, val createdAt: String, val read: Boolean = false)
