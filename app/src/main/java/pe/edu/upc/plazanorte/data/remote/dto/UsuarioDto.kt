package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class UsuarioDto(val id: String, val name: String, val dni: String, val email: String, val phone: String, val role: String) {
    fun toDomain() = Usuario(id, name, dni, email, phone, Rol.valueOf(role))
}
