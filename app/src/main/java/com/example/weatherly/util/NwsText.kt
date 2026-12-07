package com.example.weatherly.util

/** One part of an NWS alert's description: "What", "Where", "When", "Impacts"… or, for text
 * outside those headings, no heading. */
data class NwsSection(val heading: String?, val body: String)

private val HEADED = Regex("""^\*\s*([A-Za-z][A-Za-z /&-]*?)\s*\.{3}\s*(.*)$""", RegexOption.DOT_MATCHES_ALL)
private val BANNER = Regex("""^\.{3}\s*(.*?)\s*\.{3}$""", RegexOption.DOT_MATCHES_ALL)

/**
 * Splits an NWS description into sections for display. NWS writes most products as bullets like
 * `* WHAT...West winds 20 to 30 mph` separated by blank lines; shown raw, the asterisks and
 * dots made the sheet hard to read. Each bullet becomes a heading ("What") and its text. A
 * paragraph with no bullet of its own continues the section before it; one before any bullet
 * stands alone. A `...HEADLINE...` banner loses its dots. Text without bullets comes back as
 * paragraphs with no heading, unchanged.
 */
fun nwsSections(text: String): List<NwsSection> {
    val out = mutableListOf<NwsSection>()
    text.split(Regex("""\n\s*\n""")).map { it.trim() }.filter { it.isNotEmpty() }.forEach { p ->
        val headed = HEADED.matchEntire(p)
        when {
            headed != null -> out += NwsSection(
                headed.groupValues[1].trim().lowercase().replaceFirstChar { it.uppercase() },
                headed.groupValues[2].trim()
            )
            out.lastOrNull()?.heading != null -> {
                val last = out.removeAt(out.lastIndex)
                out += last.copy(body = last.body + "\n\n" + p)
            }
            else -> out += NwsSection(null, BANNER.matchEntire(p)?.groupValues?.get(1) ?: p)
        }
    }
    return out.filter { it.body.isNotBlank() || it.heading != null }
}

/** NWS lists areas as "New Castle; Kent; Inland Sussex"; read as a sentence with commas. */
fun nwsAreaList(areaDesc: String): String = areaDesc.split(';').map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")
