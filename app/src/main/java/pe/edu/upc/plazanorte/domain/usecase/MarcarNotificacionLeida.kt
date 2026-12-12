package pe.edu.upc.plazanorte.domain.usecase
import pe.edu.upc.plazanorte.domain.repository.RepositorioPlaza
class MarcarNotificacionLeida(private val repository: RepositorioPlaza) { suspend operator fun invoke(id: String) = repository.markRead(id) }
