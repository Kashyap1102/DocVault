package com.example.docvault.data.local.converters

import androidx.room.TypeConverter
import com.example.docvault.data.local.entity.DocumentCategory
import java.time.LocalDate

class RoomConverters {

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? =
        date?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? =
        value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromCategory(category: DocumentCategory): String =
        category.name

    @TypeConverter
    fun toCategory(value: String): DocumentCategory =
        DocumentCategory.valueOf(value)
}
