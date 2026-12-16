package com.subtitle.data.repository

import com.subtitle.data.local.SubtitleDatabase
import com.subtitle.model.project.Project
import com.subtitle.model.subtitle.SubtitleItem
import kotlinx.coroutines.flow.Flow

class SubtitleRepository(private val database: SubtitleDatabase) {
    private val projectDao = database.projectDao()
    private val subtitleDao = database.subtitleDao()

    val allProjects: Flow<List<Project>> = projectDao.getAllProjects()

    fun getSubtitlesByProject(projectId: Long): Flow<List<SubtitleItem>> =
        subtitleDao.getByProjectId(projectId)

    suspend fun createProject(project: Project): Long = projectDao.insert(project)

    suspend fun updateProject(project: Project) = projectDao.update(project)

    suspend fun deleteProject(projectId: Long) {
        subtitleDao.deleteByProjectId(projectId)
        projectDao.deleteById(projectId)
    }

    suspend fun saveSubtitles(items: List<SubtitleItem>) = subtitleDao.insertAll(items)

    suspend fun updateSubtitle(item: SubtitleItem) = subtitleDao.update(item)
}
