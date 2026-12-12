package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class RestablecerContrasena(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(token: String, password: String) { Reglas.password(password); repository.resetPassword(token, password) }
}
