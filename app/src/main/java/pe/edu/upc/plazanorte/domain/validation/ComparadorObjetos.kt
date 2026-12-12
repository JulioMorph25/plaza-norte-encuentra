package pe.edu.upc.plazanorte.domain.validation

import java.text.Normalizer
import java.time.LocalDate


import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*

object ComparadorObjetos {
    private val stop = setOf("para", "como", "esta", "este", "unos", "unas", "tiene", "color", "objeto", "con", "del", "una", "los", "las", "por")
    private fun words(s: String): Set<String> = Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "").split(Regex("[^a-z0-9]+"))
        .filter { it.length >= 3 && it !in stop }.toSet()
    fun similar(a: DatosObjeto, b: DatosObjeto): Boolean {
        if (a.category != b.category) return false
        if (a.category == "Otros" && words(a.otherCategory).intersect(words(b.otherCategory)).isEmpty()) return false
        return words(a.name + " " + a.description).intersect(words(b.name + " " + b.description)).size >= 2
    }
}
