package com.example.docvault.ocr

import com.example.docvault.data.local.entity.DocumentCategory
import com.example.docvault.data.local.entity.DocumentClassificationResult
import java.time.LocalDate

class DocumentRuleEngine {

    fun classify(ocrText: String): DocumentClassificationResult {

        val text = TextPreprocessor.clean(ocrText)
        val detectedKeywords = mutableListOf<String>()

        var renewalScore = 0
        var deadlineScore = 0

        // Date signals
        val dates = DateExtractor.extractDates(text)
        if (dates.isNotEmpty()) {
            renewalScore += 2
            deadlineScore += 2
        }
        if (dates.size >= 2) {
            renewalScore += 2
        }

        // Expiry / renewal keywords
        val expiryHits = KeywordDetector.detect(text, DocumentKeywords.expiryKeywords)
        val renewalHits = KeywordDetector.detect(text, DocumentKeywords.renewalKeywords)
        val deadlineHits = KeywordDetector.detect(text, DocumentKeywords.deadlineKeywords)

        renewalScore += expiryHits.size * 3
        renewalScore += renewalHits.size * 3
        deadlineScore += deadlineHits.size * 4

        detectedKeywords.addAll(expiryHits)
        detectedKeywords.addAll(renewalHits)
        detectedKeywords.addAll(deadlineHits)

        // Anchor keywords
        DocumentKeywords.anchorKeywords.forEach { (keyword, category) ->
            if (text.contains(keyword)) {
                detectedKeywords.add(keyword)
                when (category) {
                    DocumentCategory.RENEWABLE_DOCUMENT -> renewalScore += 4
                    DocumentCategory.DEADLINE_DOCUMENT -> deadlineScore += 4
                    else -> {}
                }
            }
        }

        // Final decision
        val (finalCategory, confidence) = when {
            renewalScore >= 6 && renewalScore > deadlineScore ->
                DocumentCategory.RENEWABLE_DOCUMENT to renewalScore

            deadlineScore >= 5 ->
                DocumentCategory.DEADLINE_DOCUMENT to deadlineScore

            else ->
                DocumentCategory.NON_TIME_BOUND_DOCUMENT to 0
        }

        val relevantDate = extractRelevantDate(text, dates, finalCategory)

        return DocumentClassificationResult(
            category = finalCategory,
            confidenceScore = confidence,
            extractedDate = relevantDate,
            detectedKeywords = detectedKeywords.distinct()
        )
    }

    private fun extractRelevantDate(
        text: String,
        dates: List<LocalDate>,
        category: DocumentCategory
    ): LocalDate? {

        if (dates.isEmpty()) return null

        return when (category) {
            DocumentCategory.RENEWABLE_DOCUMENT ->
                dates.maxOrNull() // expiry usually latest date

            DocumentCategory.DEADLINE_DOCUMENT ->
                dates.minOrNull() // deadline usually earliest date

            else -> null
        }
    }
}
