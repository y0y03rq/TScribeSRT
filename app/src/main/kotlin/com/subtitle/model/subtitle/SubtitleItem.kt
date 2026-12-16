package com.subtitle.model.subtitle

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subtitle_items")
data class SubtitleItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "project_id")
    val projectId: Long = 0,
    @ColumnInfo(name = "index_num")
    val indexNum: Int = 0,
    @ColumnInfo(name = "start_ms")
    val startMs: Long = 0,
    @ColumnInfo(name = "end_ms")
    val endMs: Long = 0,
    @ColumnInfo(name = "original_text")
    val originalText: String = "",
    @ColumnInfo(name = "translated_text")
    val translatedText: String? = null,
    @ColumnInfo(name = "is_edited")
    val isEdited: Boolean = false,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
