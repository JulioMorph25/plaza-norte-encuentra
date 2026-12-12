package pe.edu.upc.plazanorte.domain.usecase
import pe.edu.upc.plazanorte.domain.repository.RepositorioPlaza
class CerrarSesion(private val repository: RepositorioPlaza) { suspend operator fun invoke() = repository.logout() }
