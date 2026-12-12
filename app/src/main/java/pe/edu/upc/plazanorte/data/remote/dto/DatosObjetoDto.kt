package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class DatosObjetoDto(
    val name: String = "", val category: String = "", val otherCategory: String = "",
    val description: String = "", val date: String = "", val place: String = "",
    val photo: String = "", val comments: String = "", val photoUrl: String? = null
) {
    fun toDomain() = DatosObjeto(name, category, otherCategory, description, date, place, photo, comments, photoUrl)
}

fun DatosObjeto.toDto() = DatosObjetoDto(name, category, otherCategory, description, date, place, photo, comments, photoUrl)
