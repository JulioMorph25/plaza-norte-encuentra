package pe.edu.upc.plazanorte.domain.usecase


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

class GuardarReportePerdido(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(id: String?, draft: DatosObjeto): Reporte {
        Reglas.item(draft, false)
        return repository.saveLost(id, draft.copy(photo = if (draft.photo.isBlank()) "" else repository.uploadPhoto(draft.photo, false)))
    }
}
