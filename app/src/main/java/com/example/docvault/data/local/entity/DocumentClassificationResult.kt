package com.example.docvault.data.local.entity

import com.example.docvault.data.local.entity.DocumentCategory
import java.time.LocalDate

data class DocumentClassificationResult(
    val category: DocumentCategory,
    val confidenceScore: Int,
    val extractedDate: LocalDate?,   // expiry or deadline
    val detectedKeywords: List<String>
)