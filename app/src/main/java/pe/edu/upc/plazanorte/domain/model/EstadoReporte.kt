package pe.edu.upc.plazanorte.domain.model


import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.validation.*

enum class EstadoReporte(val label: String) {
    REGISTERED("Registrado"), IN_PROGRESS("En proceso"), RECOVERED("Recuperado"), NOT_RECOVERED("No recuperado")
}
