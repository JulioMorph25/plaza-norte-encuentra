package pe.edu.upc.plazanorte.domain.repository

/** Implementations enforce authorization; UI visibility alone is not a security boundary. */

import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.validation.*

interface RepositorioPlaza {
    suspend fun login(email: String, password: String): Usuario
    suspend fun register(input: RegistroVisitante)
    suspend fun logout()
    suspend fun recover(email: String): Recuperacion
    suspend fun resetPassword(token: String, password: String)
    suspend fun updateProfile(name: String, phone: String): Usuario
    suspend fun snapshot(): ResumenDatos
    suspend fun saveLost(id: String?, draft: DatosObjeto): Reporte
    suspend fun saveFound(draft: DatosObjeto): ObjetoEncontrado
    suspend fun updateStatus(id: String, status: EstadoReporte, verified: Boolean, foundId: String?)
    suspend fun markRead(id: String)
    suspend fun uploadPhoto(source: String, found: Boolean = false): String
    suspend fun registerDevice(token: String)
}
