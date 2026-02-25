package com.example.docvault.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.docvault.data.local.entity.ScannedDocument

@Dao
interface DocumentDao {

    @Insert
    suspend fun insert(document: ScannedDocument): Long

    @Query("SELECT * FROM documents ORDER BY importantDate ASC")
    suspend fun getAll(): List<ScannedDocument>

    @Query("""
        SELECT * FROM documents
        WHERE importantDate IS NOT NULL
        AND reminderEnabled = 1
    """)
    suspend fun getReminderEligibleDocs(): List<ScannedDocument>
}
