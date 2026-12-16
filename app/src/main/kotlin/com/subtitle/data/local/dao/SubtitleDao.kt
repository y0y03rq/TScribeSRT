package com.subtitle.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.subtitle.model.subtitle.SubtitleItem
import kotlinx.coroutines.flow.Flow

@Dao
interface SubtitleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SubtitleItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SubtitleItem>)

    @Update
    suspend fun update(item: SubtitleItem)

    @Delete
    suspend fun delete(item: SubtitleItem)

    @Query("SELECT * FROM subtitle_items WHERE project_id = :projectId ORDER BY index_num ASC")
    fun getByProjectId(projectId: Long): Flow<List<SubtitleItem>>

    @Query("SELECT * FROM subtitle_items WHERE project_id = :projectId ORDER BY index_num ASC")
    suspend fun getByProjectIdOnce(projectId: Long): List<SubtitleItem>

    @Query("DELETE FROM subtitle_items WHERE project_id = :projectId")
    suspend fun deleteByProjectId(projectId: Long)

    @Query("SELECT * FROM subtitle_items ORDER BY updated_at DESC LIMIT 20")
    fun getRecentItems(): Flow<List<SubtitleItem>>
}
