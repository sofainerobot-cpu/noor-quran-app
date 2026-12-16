package com.example.model

/**
 * Shared Arabic-aware search normalisation for every in-app search
 * (Names of Allah, prophets, surahs, reciters...): strips tashkeel and
 * tatweel, unifies hamza/ة/ى forms and Latin accents, so typing «القدوس»
 * finds «الْقُدُّوسُ» and partial names match.
 */
object SearchNormalize {

    fun normalize(s: String): String {
        val plain = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        val sb = StringBuilder(plain.length)
        for (ch in plain.lowercase()) {
            when (ch) {
                'أ', 'إ', 'آ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                'ـ' -> {}
                in 'ً'..'ٟ' -> {}
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            .replace(Regex("\\s+"), " ").trim()
    }

    /** Partial match of [query] against any of [fields], with and without
     *  the definite article («قدوس» and «القدوس» both match). */
    fun matches(query: String, vararg fields: String): Boolean {
        val q = normalize(query)
        if (q.isEmpty()) return true
        val variants = if (q.startsWith("ال") && q.length > 3) listOf(q, q.substring(2)) else listOf(q)
        return fields.any { field ->
            val text = normalize(field)
            variants.any { text.contains(it) }
        }
    }
}
