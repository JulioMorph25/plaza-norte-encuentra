package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class RegistrarVisitante(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(input: RegistroVisitante) { Reglas.registration(input); repository.register(input.copy(email = input.email.trim().lowercase(), name = input.name.trim())) }
}
