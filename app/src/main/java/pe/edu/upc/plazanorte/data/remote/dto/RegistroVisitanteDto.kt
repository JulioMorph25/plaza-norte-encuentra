package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class RegistroVisitanteDto(val name: String, val dni: String, val email: String, val password: String, val phone: String) {
    fun toDomain() = RegistroVisitante(name, dni, email, password, phone)
}

fun RegistroVisitante.toDto() = RegistroVisitanteDto(name, dni, email, password, phone)
