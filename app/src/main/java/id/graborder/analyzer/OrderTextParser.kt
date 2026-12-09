
package id.graborder.analyzer

data class ParsedOrder(
    val fare: Int?,
    val distancesKm: List<Double>,
    val raw: String,
    val minutes: Int? = null
)

object OrderTextParser {

    fun parse(raw: String): ParsedOrder {
        val normalized = raw
            .replace("\u00a0", " ")
            .replace(",", ".")

        // Cari nominal rupiah yang memiliki label jelas.
        val fareRegex = Regex(
            """(?i)(?:rp\.?\s*)(\d{1,3}(?:[.,]\d{3})+|\d{4,6})"""
        )

        val fare = fareRegex.findAll(raw)
            .mapNotNull {
                it.groupValues[1]
                    .replace(".", "")
                    .replace(",", "")
                    .toIntOrNull()
            }
            .firstOrNull { it in 5_000..500_000 }

        // Cari jarak dalam kilometer.
        val kmRegex = Regex(
            """(?i)(\d+(?:[.,]\d+)?)\s*(?:km|kilometer)"""
        )

        val distances = kmRegex.findAll(normalized)
            .mapNotNull {
                it.groupValues[1]
                    .replace(",", ".")
                    .toDoubleOrNull()
            }
            .filter { it in 0.1..100.0 }
            .distinct()
            .toList()

        // Cari estimasi waktu dalam menit.
        val timeRegex = Regex(
            """(?i)(\d{1,3})\s*(?:menit|min)\b"""
        )

        val minutes = timeRegex.findAll(normalized)
            .mapNotNull { it.groupValues[1].toIntOrNull() }
            .firstOrNull { it in 1..600 }

        return ParsedOrder(
            fare = fare,
            distancesKm = distances,
            raw = raw,
            minutes = minutes
        )
    }
}
