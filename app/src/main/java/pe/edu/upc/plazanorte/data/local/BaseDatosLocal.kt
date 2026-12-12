package pe.edu.upc.plazanorte.data.local

import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*
import java.security.SecureRandom
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.util.Base64
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CuentaLocal(val user: Usuario, val hash: String, val salt: String)
data class EnlaceRecuperacionLocal(val userId: String, val token: String, val expiresAt: Long)
data class BaseDatosLocal(val accounts: List<CuentaLocal> = emptyList(), val reports: List<Reporte> = emptyList(), val found: List<ObjetoEncontrado> = emptyList(), val matches: List<Coincidencia> = emptyList(), val notices: List<Notificacion> = emptyList(), val resets: List<EnlaceRecuperacionLocal> = emptyList())
interface AlmacenLocal { fun read(): BaseDatosLocal?; fun write(value: BaseDatosLocal) }

object Contrasenas {
    fun salt(): String = Base64.getEncoder().encodeToString(ByteArray(16).also { SecureRandom().nextBytes(it) })
    fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), 120000, 256)
        return try { Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded) } finally { spec.clearPassword() }
    }
    fun matches(password: String, account: CuentaLocal) = MessageDigest.isEqual(hash(password, account.salt).toByteArray(), account.hash.toByteArray())
    fun account(user: Usuario, password: String): CuentaLocal { val salt = salt(); return CuentaLocal(user, hash(password, salt), salt) }
}

