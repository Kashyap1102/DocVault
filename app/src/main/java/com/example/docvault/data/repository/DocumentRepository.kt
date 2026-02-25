package com.example.docvault.data.repository

import android.content.Context
import com.example.docvault.data.local.dao.DocumentDao
import com.example.docvault.data.local.entity.DocumentClassificationResult
import com.example.docvault.data.local.entity.ScannedDocument

class DocumentRepository(
    private val dao: DocumentDao,
    private val context: Context
) {

    suspend fun saveAndSchedule(
        title: String,
        ocrText: String,
        classification: DocumentClassificationResult
    ) {

        val document = ScannedDocument(
            title = title,
            rawText = ocrText,
            category = classification.category,
            importantDate = classification.extractedDate,
            confidenceScore = classification.confidenceScore
        )

        val id = dao.insert(document)

        if (document.reminderEnabled && document.importantDate != null) {
            ReminderScheduler.schedule(context, id, document)
        }
    }
}

