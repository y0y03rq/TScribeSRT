package com.subtitle.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SubtitleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subtitle: SubtitleItem)

    @Query("DELETE FROM subtitle_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM subtitle_items WHERE project_id = :projectId ORDER BY indexNum ASC")
    Flow<List<SubtitleItem>> getByProjectId(projectId: String)

    @Query("SELECT * FROM subtitle_items ORDER BY createdAt DESC LIMIT 10")
    Flow<List<SubtitleItem>> getRecentItems()

    @Query("UPDATE subtitle_items SET translated_text = :text WHERE id = :id")
    suspend fun updateTranslation(id: String, text: String)
}
