package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

data class RegistroVisitante(val name: String, val dni: String, val email: String, val password: String, val phone: String)
