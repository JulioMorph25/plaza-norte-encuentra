package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

data class DatosObjeto(
    val name: String = "", val category: String = "", val otherCategory: String = "",
    val description: String = "", val date: String = "", val place: String = "",
    val photo: String = "", val comments: String = "", val photoUrl: String? = null
)
