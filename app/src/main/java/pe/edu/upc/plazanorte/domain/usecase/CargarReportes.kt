package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class CargarReportes(private val repository: RepositorioPlaza) { suspend operator fun invoke() = repository.snapshot() }
