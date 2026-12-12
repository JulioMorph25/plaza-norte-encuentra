package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class NotificacionDto(val id: String, val ownerId: String, val reportId: String, val foundId: String, val title: String, val createdAt: String, val read: Boolean = false) {
    fun toDomain() = Notificacion(id, ownerId, reportId, foundId, title, createdAt, read)
}
