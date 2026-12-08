package id.graborder.analyzer

data class ParsedOrder(val fare: Int?, val distancesKm: List<Double>, val raw: String)

object OrderTextParser {
    fun parse(raw: String): ParsedOrder {
        val normalized = raw.replace("\u00a0", " ")
        val moneyRegex = Regex("(?i)(?:rp\\.?\\s*)?(\\d{1,3}(?:[.,]\\d{3})+|\\d{4,6})")
        val fare = moneyRegex.findAll(normalized).mapNotNull { m ->
            m.groupValues[1].replace(".", "").replace(",", "").toIntOrNull()
        }.firstOrNull { it in 5_000..500_000 }
        val kmRegex = Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*(?:km|kilometer)")
        val distances = kmRegex.findAll(normalized).mapNotNull {
            it.groupValues[1].replace(",", ".").toDoubleOrNull()
        }.filter { it in 0.0..100.0 }.toList()
        return ParsedOrder(fare, distances, raw)
    }
}
