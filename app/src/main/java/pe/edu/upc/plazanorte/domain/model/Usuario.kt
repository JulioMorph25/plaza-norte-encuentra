package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

data class Usuario(val id: String, val name: String, val dni: String, val email: String, val phone: String, val role: Rol)
