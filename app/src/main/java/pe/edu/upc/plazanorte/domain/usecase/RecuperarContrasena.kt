package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class RecuperarContrasena(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(email: String): Recuperacion {
        if (!Reglas.email(email)) throw ErrorValidacion("Ingresa un correo válido.")
        return repository.recover(email.trim().lowercase())
    }
}
