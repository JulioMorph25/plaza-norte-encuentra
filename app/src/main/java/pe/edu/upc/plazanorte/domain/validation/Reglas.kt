package pe.edu.upc.plazanorte.domain.validation

import java.text.Normalizer
import java.time.LocalDate


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*

object Reglas {
    fun email(value: String) = value.trim().matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
    fun password(value: String) {
        if (value.length < 8 || value.none(Char::isLetter) || value.none(Char::isDigit))
            throw ErrorValidacion("La contraseña debe tener al menos 8 caracteres, letras y números.")
    }
    fun registration(r: RegistroVisitante) {
        if (r.name.trim().split(Regex("\\s+")).size < 2) throw ErrorValidacion("Ingresa nombres y apellidos.")
        if (!r.dni.matches(Regex("[0-9]{8}"))) throw ErrorValidacion("El DNI debe tener 8 dígitos.")
        if (!email(r.email)) throw ErrorValidacion("Ingresa un correo electrónico válido.")
        if (!r.phone.replace(" ", "").matches(Regex("(\\+51)?9[0-9]{8}"))) throw ErrorValidacion("Ingresa un celular peruano de 9 dígitos.")
        password(r.password)
    }
    fun item(d: DatosObjeto, found: Boolean) {
        if (d.name.trim().length < 3) throw ErrorValidacion("Describe el nombre del objeto (mínimo 3 caracteres).")
        if (d.category !in categories) throw ErrorValidacion("Selecciona una categoría.")
        if (d.category == "Otros" && d.otherCategory.isBlank()) throw ErrorValidacion("Especifica la categoría Otros.")
        if (d.description.trim().length < 10) throw ErrorValidacion("Describe las características del objeto (mínimo 10 caracteres).")
        if (d.description.length > 1000) throw ErrorValidacion("La descripción admite hasta 1000 caracteres.")
        if (!found && (d.date.isBlank() || d.place.isBlank())) throw ErrorValidacion("La fecha y el lugar de la pérdida son obligatorios.")
        if (d.date.isNotBlank()) {
            val date = runCatching { LocalDate.parse(d.date) }.getOrNull() ?: throw ErrorValidacion("Selecciona una fecha válida.")
            if (date.isAfter(LocalDate.now())) throw ErrorValidacion("La fecha no puede estar en el futuro.")
        }
        if (found && d.photo.isBlank()) throw ErrorValidacion("Adjunta una fotografía del objeto encontrado.")
    }
    fun canEdit(user: Usuario, report: Reporte) {
        if (user.role != Rol.VISITOR || report.ownerId != user.id) throw ErrorValidacion("No tienes acceso a este reporte.")
        if (report.status != EstadoReporte.REGISTERED) throw ErrorValidacion("Solo puedes editar reportes en estado Registrado.")
    }
    fun staff(user: Usuario) { if (user.role != Rol.STAFF) throw ErrorValidacion("Esta acción requiere personal autorizado.") }
    fun status(status: EstadoReporte, verified: Boolean) {
        if (status == EstadoReporte.RECOVERED && !verified) throw ErrorValidacion("Confirma la verificación presencial y la entrega del objeto.")
    }
}

/** Transparent baseline: same category + shared meaningful terms in name/description. No visual AI. */
