import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateExtractor {

    private val datePatterns = listOf(
        Regex("\\b\\d{2}/\\d{2}/\\d{4}\\b"),  // 31/03/2024
        Regex("\\b\\d{4}-\\d{2}-\\d{2}\\b"),  // 2024-03-31
        Regex("\\b\\d{2} [a-zA-Z]{3,9} \\d{4}\\b") // 31 March 2024
    )

    fun extractDates(text: String): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()

        datePatterns.forEach { pattern ->
            pattern.findAll(text).forEach { match ->
                parseDate(match.value)?.let { dates.add(it) }
            }
        }
        return dates
    }

    private fun parseDate(value: String): LocalDate? {
        val formats = listOf(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd MMMM yyyy"),
            DateTimeFormatter.ofPattern("dd MMM yyyy")
        )

        for (format in formats) {
            try {
                return LocalDate.parse(value, format)
            } catch (_: Exception) { }
        }
        return null
    }
}
