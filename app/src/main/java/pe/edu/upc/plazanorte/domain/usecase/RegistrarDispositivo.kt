package pe.edu.upc.plazanorte.domain.usecase
import pe.edu.upc.plazanorte.domain.repository.RepositorioPlaza
class RegistrarDispositivo(private val repository: RepositorioPlaza) { suspend operator fun invoke(token: String) = repository.registerDevice(token) }
