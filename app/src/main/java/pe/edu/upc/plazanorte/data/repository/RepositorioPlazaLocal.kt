package pe.edu.upc.plazanorte.data.repository

import pe.edu.upc.plazanorte.data.local.*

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

class RepositorioPlazaLocal(private val store: AlmacenLocal) : RepositorioPlaza {
    private val mutex = Mutex()
    private var database: BaseDatosLocal? = null
    private var current: Usuario? = null
    private fun db(): BaseDatosLocal = database ?: (store.read() ?: seed().also(store::write)).also { database = it }
    private fun persist(value: BaseDatosLocal) { store.write(value); database = value }
    private fun user() = current ?: throw ErrorValidacion("Inicia sesión para continuar.")
    override suspend fun login(email: String, password: String): Usuario = mutex.withLock {
        val account = db().accounts.find { it.user.email.equals(email.trim(), true) }
        if (account == null || !Contrasenas.matches(password, account)) throw ErrorValidacion("Correo o contraseña incorrectas")
        account.user.also { current = it }
    }
    override suspend fun register(input: RegistroVisitante) = mutex.withLock {
        Reglas.registration(input)
        val d = db()
        if (d.accounts.any { it.user.email.equals(input.email.trim(), true) || it.user.dni == input.dni }) throw ErrorValidacion("El correo o DNI ya está asociado a una cuenta.")
        val u = Usuario(UUID.randomUUID().toString(), input.name.trim(), input.dni, input.email.trim().lowercase(), input.phone, Rol.VISITOR)
        persist(d.copy(accounts = d.accounts + Contrasenas.account(u, input.password)))
    }
    override suspend fun logout() = mutex.withLock { current = null }
    override suspend fun recover(email: String): Recuperacion = mutex.withLock {
        val d = db(); val account = d.accounts.find { it.user.email.equals(email.trim(), true) }
        val token = java.security.SecureRandom().nextInt(1_000_000).toString().padStart(6, '0')
        if (account != null) persist(d.copy(resets = d.resets.filter { it.userId != account.user.id } + EnlaceRecuperacionLocal(account.user.id, token, System.currentTimeMillis() + 900000)))
        // Solo el modo local muestra el código de demostración; la nube lo envía por correo.
        if (account == null) throw ErrorValidacion("Este correo no está registrado")
        Recuperacion("Código de demostración generado. Ingrésalo en la aplicación.", token)
    }
    override suspend fun resetPassword(token: String, password: String) = mutex.withLock {
        Reglas.password(password); val d = db()
        val correo = token.substringBefore('|')
        val codigo = token.substringAfter('|', "")
        val ticket = d.resets.find { reset -> reset.token == codigo && reset.expiresAt > System.currentTimeMillis() && d.accounts.any { it.user.id == reset.userId && it.user.email.equals(correo, true) } } ?: throw ErrorValidacion("El código es inválido o venció. Solicita uno nuevo.")
        persist(d.copy(accounts = d.accounts.map { if (it.user.id == ticket.userId) Contrasenas.account(it.user, password) else it }, resets = d.resets.filter { it.userId != ticket.userId }))
        if (current?.id == ticket.userId) current = null
    }
    override suspend fun updateProfile(name: String, phone: String): Usuario = mutex.withLock {
        val u = user()
        val updated = u.copy(name = name, phone = phone)
        val d = db()
        persist(d.copy(accounts = d.accounts.map { account ->
            if (account.user.id == u.id) account.copy(user = updated) else account
        }))
        current = updated
        updated
    }
    override suspend fun snapshot(): ResumenDatos = mutex.withLock {
        val u = user(); val d = db(); val reports = d.reports.filter { u.role == Rol.STAFF || it.ownerId == u.id }
        val matches = d.matches.filter { m -> reports.any { it.id == m.reportId } }
        ResumenDatos(reports.sortedByDescending { it.createdAt }, d.found.filter { u.role == Rol.STAFF || matches.any { m -> m.foundId == it.id } }, matches, d.notices.filter { it.ownerId == u.id }.sortedByDescending { it.createdAt })
    }
    override suspend fun saveLost(id: String?, draft: DatosObjeto): Reporte = mutex.withLock {
        val u = user(); if (u.role != Rol.VISITOR) throw ErrorValidacion("Esta función corresponde a visitantes.")
        Reglas.item(draft, false); val d = db()
        val old = id?.let { value -> d.reports.find { it.id == value } ?: throw ErrorValidacion("El reporte no está disponible.") }
        if (old != null) Reglas.canEdit(u, old)
        val report = old?.copy(item = draft) ?: Reporte("PN-" + UUID.randomUUID().toString().take(8).uppercase(), u.id, draft, EstadoReporte.REGISTERED, Instant.now().toString())
        persist(reconcile(d.copy(reports = d.reports.filter { it.id != report.id } + report))); report
    }
    override suspend fun saveFound(draft: DatosObjeto): ObjetoEncontrado = mutex.withLock {
        Reglas.staff(user()); Reglas.item(draft, true); val d = db()
        val found = ObjetoEncontrado("OBJ-" + UUID.randomUUID().toString().take(8).uppercase(), draft, Instant.now().toString())
        persist(reconcile(d.copy(found = d.found + found))); found
    }
    override suspend fun updateStatus(id: String, status: EstadoReporte, verified: Boolean, foundId: String?) = mutex.withLock {
        Reglas.staff(user()); Reglas.status(status, verified); val d = db()
        val report = d.reports.find { it.id == id } ?: throw ErrorValidacion("El reporte no está disponible.")
        if (report.status == EstadoReporte.RECOVERED || report.status == EstadoReporte.NOT_RECOVERED) throw ErrorValidacion("El reporte ya está cerrado.")
        if (status == EstadoReporte.RECOVERED && d.matches.none { it.reportId == id && it.foundId == foundId }) throw ErrorValidacion("Selecciona el objeto encontrado que se entregó.")
        val updated = d.copy(reports = d.reports.map { if (it.id == id) it.copy(status = status) else it }, found = d.found.map { if (status == EstadoReporte.RECOVERED && it.id == foundId) it.copy(available = false) else it })
        persist(reconcile(updated))
    }
    override suspend fun markRead(id: String) = mutex.withLock {
        val u = user(); val d = db()
        persist(d.copy(notices = d.notices.map { if (it.id == id && it.ownerId == u.id) it.copy(read = true) else it }))
    }
    override suspend fun uploadPhoto(source: String, found: Boolean): String { user(); return source }
    override suspend fun registerDevice(token: String) { user() /* No remote push in local flavor. */ }

    private fun reconcile(d: BaseDatosLocal): BaseDatosLocal {
        val matches = d.reports.filter { it.status in listOf(EstadoReporte.REGISTERED, EstadoReporte.IN_PROGRESS) }.flatMap { r ->
            d.found.filter { it.available && ComparadorObjetos.similar(r.item, it.item) }.map { Coincidencia(r.id, it.id) }
        }
        val notices = matches.filter { m -> d.notices.none { it.reportId == m.reportId && it.foundId == m.foundId } }.map { m ->
            Notificacion(UUID.randomUUID().toString(), d.reports.first { it.id == m.reportId }.ownerId, m.reportId, m.foundId, "Nueva posible coincidencia", Instant.now().toString())
        }
        return d.copy(matches = matches, notices = d.notices + notices)
    }
    private fun seed(): BaseDatosLocal {
        val visitor = Usuario("visitor-demo", "Juan Carlos Pérez Morales", "72458912", "visitante@demo.pe", "987654321", Rol.VISITOR)
        val staff = Usuario("staff-demo", "Personal Plaza Norte", "12345678", "personal@demo.pe", "987654322", Rol.STAFF)
        val now = Instant.now().toString(); val date = LocalDate.now().minusDays(1).toString()
        val backpack = DatosObjeto("Mochila azul", categories[0], description = "Mochila azul marca Explorer con bolsillo frontal y tirantes marrones", date = date, place = "Patio de comidas, segundo nivel", photo = "demo:backpack", comments = "Llevaba un llavero plateado y una libreta de notas.")
        val wallet = DatosObjeto("Billetera de cuero marrón", categories[1], description = "Billetera marrón de cuero con compartimentos para tarjetas", date = date, place = "Patio de comidas", photo = "demo:wallet")
        val reports = listOf(Reporte("PN-84291", visitor.id, backpack, EstadoReporte.IN_PROGRESS, now), Reporte("PN-84288", visitor.id, wallet, EstadoReporte.REGISTERED, now), Reporte("PN-84280", visitor.id, DatosObjeto("Audífonos inalámbricos", categories[2], description = "Audífonos blancos con estuche", date = date, place = "Segundo nivel", photo = "demo:headphones"), EstadoReporte.RECOVERED, now), Reporte("PN-84190", visitor.id, DatosObjeto("Casaca impermeable gris", categories[3], description = "Casaca gris con capucha", date = date, place = "Área común", photo = "demo:jacket"), EstadoReporte.NOT_RECOVERED, now))
        return reconcile(BaseDatosLocal(accounts = listOf(Contrasenas.account(visitor, "Visitante123"), Contrasenas.account(staff, "Personal123")), reports = reports, found = listOf(ObjetoEncontrado("OBJ-1094", backpack.copy(name = "Mochila azul con asas marrones", comments = "", place = "Zona bancaria, segundo nivel"), now), ObjetoEncontrado("OBJ-1098", backpack.copy(name = "Mochila deportiva azul", comments = ""), now))))
    }
}
