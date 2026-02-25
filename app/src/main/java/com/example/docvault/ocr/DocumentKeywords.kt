import com.example.docvault.data.local.entity.DocumentCategory

object DocumentKeywords {

    val expiryKeywords = listOf(
        "expiry", "expires on", "valid till", "valid until",
        "valid up to", "validity"
    )

    val renewalKeywords = listOf(
        "renew", "renewal", "renew before",
        "policy period", "subscription",
        "annual", "yearly", "monthly", "premium"
    )

    val deadlineKeywords = listOf(
        "last date", "deadline", "due date",
        "submit before", "due by", "exam date"
    )

    val anchorKeywords = mapOf(
        "insurance" to DocumentCategory.RENEWABLE_DOCUMENT,
        "policy" to DocumentCategory.RENEWABLE_DOCUMENT,
        "license" to DocumentCategory.RENEWABLE_DOCUMENT,
        "passport" to DocumentCategory.RENEWABLE_DOCUMENT,
        "visa" to DocumentCategory.DEADLINE_DOCUMENT,
        "exam" to DocumentCategory.DEADLINE_DOCUMENT,
        "application" to DocumentCategory.DEADLINE_DOCUMENT,
        "bill" to DocumentCategory.RENEWABLE_DOCUMENT
    )
}
