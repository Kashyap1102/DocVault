package com.example.docvault.utils

fun detectDocumentType(text: String): String {
    val lower = text.lowercase()

    return when {
        listOf("fixed deposit", "fd", "maturity amount", "interest rate")
            .any { lower.contains(it) } -> "Fixed Deposit"

        listOf("insurance", "policy number", "premium", "sum assured")
            .any { lower.contains(it) } -> "Insurance"

        listOf("mutual fund", "nav", "folio")
            .any { lower.contains(it) } -> "Mutual Fund"

        else -> "Other Document"
    }
}
