package com.example.yeddit.data

import java.text.Normalizer
import java.util.Locale

private val Turkish = Locale.forLanguageTag("tr-TR")
private val Accents = Regex("\\p{Mn}+")

// "Şahin" -> "sahin", "Işık" -> "isik", so search works with and without Turkish letters
fun foldForSearch(text: String): String =
    Normalizer.normalize(text.lowercase(Turkish).replace('ı', 'i'), Normalizer.Form.NFD).replace(Accents, "")

// Every word of the query has to appear somewhere in the fields
fun matchesSearch(query: String, vararg fields: String): Boolean {
    val text = foldForSearch(fields.joinToString(" "))
    return foldForSearch(query.trim().removePrefix("#")).split(" ").filter { it.isNotEmpty() }.all { it in text }
}
