package com.subtitle.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Insert
    suspend fun insert(project: Project)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    Flow<List<Project>> getAllProjects()

    @Query("SELECT * FROM projects WHERE id = :id")
    fun getProjectById(id: String): Project?
}
