package com.example.docvault.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.docvault.data.local.entity.DocumentCategory
import java.time.LocalDate

@Entity(tableName = "documents")
data class ScannedDocument(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,                   // "Car Insurance"
    val rawText: String,                 // OCR text

    val category: DocumentCategory,      // RENEWABLE / DEADLINE / NON

    val importantDate: LocalDate?,       // expiry or deadline
    val confidenceScore: Int,

    val createdAt: LocalDate = LocalDate.now(),

    val reminderEnabled: Boolean = true,
    val reminderDaysBefore: Int = 7      // notify 7 days before
)
