package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class IniciarSesion(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(email: String, password: String): Usuario {
        if (!Reglas.email(email) || password.isBlank()) throw ErrorValidacion("Ingresa correo y contraseña válidos.")
        return repository.login(email.trim().lowercase(), password)
    }
}
