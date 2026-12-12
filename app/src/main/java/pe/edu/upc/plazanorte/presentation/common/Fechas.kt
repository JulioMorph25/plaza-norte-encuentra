package pe.edu.upc.plazanorte.presentation.common

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Fechas {
    val idioma: Locale = Locale.forLanguageTag("es-PE")
    private val fecha = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' uuuu", idioma)
    private val fechaHora = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' uuuu, HH:mm", idioma)
    fun mostrar(valor: String): String = if (valor.isBlank()) "No especificada" else
        runCatching { LocalDate.parse(valor).format(fecha) }.getOrDefault("Fecha no disponible")
    fun mostrarHora(valor: String): String = runCatching {
        OffsetDateTime.parse(valor).atZoneSameInstant(ZoneId.of("America/Lima")).format(fechaHora)
    }.getOrDefault("Fecha no disponible")
}
