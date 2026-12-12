package pe.edu.upc.plazanorte.domain.usecase

import pe.edu.upc.plazanorte.domain.model.Usuario
import pe.edu.upc.plazanorte.domain.repository.RepositorioPlaza
import pe.edu.upc.plazanorte.domain.validation.ErrorValidacion

class ActualizarPerfil(private val repository: RepositorioPlaza) {
    suspend operator fun invoke(name: String, phone: String): Usuario {
        val cleanName = name.trim().replace(Regex("\\s+"), " ")
        val cleanPhone = phone.filter(Char::isDigit)
        if (cleanName.split(" ").size < 2 || cleanName.length > 120)
            throw ErrorValidacion("Ingresa nombres y apellidos válidos.")
        if (!cleanPhone.matches(Regex("9[0-9]{8}")))
            throw ErrorValidacion("El celular debe tener 9 dígitos y empezar por 9.")
        return repository.updateProfile(cleanName, "+51$cleanPhone")
    }
}
