package pe.edu.upc.plazanorte

import pe.edu.upc.plazanorte.data.repository.RepositorioPlazaLocal
import org.junit.Assert.*
import org.junit.Test
import kotlinx.coroutines.runBlocking
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*
import pe.edu.upc.plazanorte.data.local.*
import java.time.LocalDate

class BusinessRulesTest {
    private fun draft() = DatosObjeto("Mochila azul", categories[0], description = "Mochila azul de tela con cierre", date = LocalDate.now().toString(), place = "Patio de comidas")
    private class MemoryStore : AlmacenLocal { var value: BaseDatosLocal? = null; var fail = false
        override fun read() = value
        override fun write(value: BaseDatosLocal) { if (fail) throw java.io.IOException("Disk full"); this.value = value }
    }
    private fun rejected(block: () -> Unit) { try { block(); fail("Expected validation failure") } catch (_: ErrorValidacion) {} }
    @Test fun registrationRequiresDniAndValidEmail() {
        val valid = RegistroVisitante("Ana Pérez", "87654321", "ana@example.com", "Segura123", "987654321")
        Reglas.registration(valid)
        rejected { Reglas.registration(valid.copy(dni = "123")) }; rejected { Reglas.registration(valid.copy(email = "ana@")) }
    }
    @Test fun lostPhotoOptionalButFoundPhotoRequired() {
        Reglas.item(draft(), false); rejected { Reglas.item(draft(), true) }
        Reglas.item(draft().copy(date = "", place = "", photo = "photo.jpg"), true)
        rejected { Reglas.item(draft().copy(category = "Otros"), false) }
        rejected { Reglas.item(draft().copy(date = LocalDate.now().plusDays(1).toString()), false) }
    }
    @Test fun matchingUsesCategoryAndMeaningfulWords() {
        assertTrue(ComparadorObjetos.similar(draft(), draft().copy(name = "Mochila azul encontrada")))
        assertFalse(ComparadorObjetos.similar(draft(), draft().copy(category = "Electrónica")))
        assertFalse(ComparadorObjetos.similar(draft(), draft().copy(name = "Bolso rojo", description = "Bolso rojo con correas negras")))
    }
    @Test fun editingRequiresOwnerAndRegisteredState() {
        val u = Usuario("1", "Ana Pérez", "87654321", "ana@example.com", "987654321", Rol.VISITOR)
        val report = Reporte("R", "1", draft(), EstadoReporte.REGISTERED, "now")
        Reglas.canEdit(u, report)
        rejected { Reglas.canEdit(u, report.copy(ownerId = "2")) }
        rejected { Reglas.canEdit(u, report.copy(status = EstadoReporte.IN_PROGRESS)) }
        rejected { Reglas.status(EstadoReporte.RECOVERED, false) }
    }
    @Test fun endToEndLocalOwnershipMatchingDeliveryAndPersistence() = runBlocking {
        val store = MemoryStore(); val repo = RepositorioPlazaLocal(store)
        repo.register(RegistroVisitante("Ana Pérez", "87654321", "ana@example.com", "Segura123", "987654321"))
        repo.login("ana@example.com", "Segura123")
        assertTrue(repo.snapshot().reports.isEmpty())
        val report = repo.saveLost(null, draft())
        assertEquals(1, repo.snapshot().reports.size)
        assertTrue(repo.snapshot().matches.any { it.reportId == report.id })
        try { repo.updateStatus(report.id, EstadoReporte.IN_PROGRESS, false, null); fail() } catch (_: ErrorValidacion) {}
        try { repo.saveLost("PN-84288", draft()); fail() } catch (_: ErrorValidacion) {}
        repo.logout(); repo.login("personal@demo.pe", "Personal123")
        repo.updateStatus(report.id, EstadoReporte.IN_PROGRESS, false, null)
        repo.updateStatus(report.id, EstadoReporte.RECOVERED, true, "OBJ-1094")
        val reopened = RepositorioPlazaLocal(store); reopened.login("ana@example.com", "Segura123")
        assertEquals(EstadoReporte.RECOVERED, reopened.snapshot().reports.single().status)
        assertTrue(reopened.snapshot().matches.isEmpty())
    }
    @Test fun duplicateAndResetTokenSingleUse() = runBlocking {
        val repo = RepositorioPlazaLocal(MemoryStore())
        try { repo.register(RegistroVisitante("Otro Usuario", "72458912", "otro@example.com", "Segura123", "987654321")); fail() } catch (_: ErrorValidacion) {}
        val token = repo.recover("visitante@demo.pe").localToken!!
        assertTrue(token.matches(Regex("[0-9]{6}")))
        try { repo.resetPassword("otra@demo.pe|$token", "Nueva1234"); fail() } catch (_: ErrorValidacion) {}
        repo.resetPassword("visitante@demo.pe|$token", "Nueva1234")
        assertEquals(Rol.VISITOR, repo.login("visitante@demo.pe", "Nueva1234").role)
        try { repo.resetPassword("visitante@demo.pe|$token", "Otra1234"); fail() } catch (_: ErrorValidacion) {}
        try { repo.login("visitante@demo.pe", "Visitante123"); fail() } catch (_: ErrorValidacion) {}
        Unit
    }
    @Test fun failedPersistenceDoesNotPublishSuccessfulMutation() = runBlocking {
        val store = MemoryStore(); val repo = RepositorioPlazaLocal(store); repo.login("visitante@demo.pe", "Visitante123")
        val before = repo.snapshot(); store.fail = true
        try { repo.saveLost(null, draft()); fail() } catch (_: java.io.IOException) {}
        assertEquals(before, repo.snapshot())
    }
}
