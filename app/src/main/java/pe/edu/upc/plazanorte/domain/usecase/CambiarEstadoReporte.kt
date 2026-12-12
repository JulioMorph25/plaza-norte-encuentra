package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class CambiarEstadoReporte(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(id: String, status: EstadoReporte, verified: Boolean, foundId: String?) {
        Reglas.status(status, verified); repository.updateStatus(id, status, verified, foundId)
    }
}
