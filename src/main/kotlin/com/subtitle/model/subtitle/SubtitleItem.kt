package com.subtitle.model.subtitle

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subtitle_items")
data class SubtitleItem(
    @PrimaryKey(autoGenerate = false) val id: String = java.util.UUID.randomUUID().toString(),
    @ColumnInfo(name = "project_id") val projectId: String,
    @ColumnInfo(name = "index_num") val indexNum: Int,
    @ColumnInfo(name = "timestamp_start") val timestampStart: String,
    @ColumnInfo(name = "timestamp_end") val timestampEnd: String,
    @ColumnInfo(name = "original_text") val originalText: String,
    @ColumnInfo(name = "translated_text") val translatedText: String = "",
    @ColumnInfo(name = "source_lang") val sourceLang: String = "auto",
    @ColumnInfo(name = "target_lang") val targetLang: String = "en",
    @ColumnInfo(name = "file_format") val fileFormat: String = "srt",
    @ColumnInfo(name = "file_path") val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
