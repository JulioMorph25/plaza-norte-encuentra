package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class RegistrarObjetoEncontrado(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(draft: DatosObjeto): ObjetoEncontrado {
        Reglas.item(draft, true)
        return repository.saveFound(draft.copy(photo = repository.uploadPhoto(draft.photo, true)))
    }
}
