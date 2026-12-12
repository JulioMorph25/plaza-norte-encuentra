package pe.edu.upc.plazanorte
import com.google.gson.Gson
import org.junit.Test
import org.junit.Assert.*
import pe.edu.upc.plazanorte.domain.model.*
class ContratoJsonTest {
 @Test fun nombresEspanolesConservanContratoAws() {
  val gson = Gson()
  val json = """{"id":"PN-1","ownerId":"u1","item":{"name":"Mochila","category":"Otros","description":"Azul","photo":"s3:foto"},"status":"IN_PROGRESS","createdAt":"2026-11-29"}"""
  val reporte = gson.fromJson(json, pe.edu.upc.plazanorte.data.remote.dto.ReporteDto::class.java).toDomain()
  assertEquals(EstadoReporte.IN_PROGRESS, reporte.status)
  assertEquals("s3:foto", reporte.item.photo)
  val output = gson.toJsonTree(reporte).asJsonObject
  assertEquals("u1", output.get("ownerId").asString)
  assertEquals("IN_PROGRESS", output.get("status").asString)
  assertEquals("Mochila", output.getAsJsonObject("item").get("name").asString)
  assertEquals("STAFF", gson.fromJson("\"STAFF\"", Rol::class.java).name)
 }

 @Test fun solicitudesRenombradasMantienenCamposAws() {
  val gson = Gson()
  val ejemplos = listOf(
   pe.edu.upc.plazanorte.data.remote.dto.SolicitudInicioSesion("correo", "clave") to setOf("email", "password"),
   pe.edu.upc.plazanorte.data.remote.dto.SolicitudCorreo("correo") to setOf("correo"),
   pe.edu.upc.plazanorte.data.remote.dto.SolicitudRestablecimiento("correo", "123456", "clave") to setOf("correo", "codigo", "contrasena"),
   pe.edu.upc.plazanorte.data.remote.dto.SolicitudEstado(EstadoReporte.RECOVERED.name, true, "obj") to setOf("status", "verified", "foundId"),
   pe.edu.upc.plazanorte.data.remote.dto.SolicitudDispositivo("token") to setOf("token", "platform"),
   pe.edu.upc.plazanorte.data.remote.dto.SolicitudSubida("image/jpeg", 100L) to setOf("contentType", "size"),
   pe.edu.upc.plazanorte.data.remote.dto.ReferenciaFoto("s3:foto") to setOf("reference")
  )
  ejemplos.forEach { (dto, campos) -> assertEquals(campos, gson.toJsonTree(dto).asJsonObject.keySet()) }
  val ticket = gson.fromJson("""{"uploadUrl":"https://example.com/foto","key":"foto"}""", pe.edu.upc.plazanorte.data.remote.dto.AutorizacionSubida::class.java)
  assertEquals("foto", ticket.key)
  assertEquals("https://example.com/foto", ticket.uploadUrl)
 }
}
