package com.subtitle.repository

import com.subtitle.database.SubtitleDatabase
import com.subtitle.database.dao.ProjectDao
import com.subtitle.database.dao.SubtitleDao
import com.subtitle.format.SrtParser
import com.subtitle.format.VttParser
import com.subtitle.format.SubtitleFileUtil
import com.subtitle.model.project.Project
import com.subtitle.model.subtitle.SubtitleItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.isCancelled

class SubtitleRepository(private val database: SubtitleDatabase) {
    private val _projectDao = database.projectDao()
    private val _subtitleDao = database.subtitleDao()

    // Projects Flow
    val allProjects: Flow<List<Project>> = _projectDao.getAllProjects()

    // Subtitles Flow
    val subtitlesByProject: (projectId: String) -> Flow<List<SubtitleItem>>
        get() = _subtitleDao.getByProjectId("")

    // --- Project Operations ---
    suspend fun insertProject(project: Project) {
        database.writeTransaction { _projectDao.insert(project) }
    }

    suspend fun deleteProject(id: String) {
        _projectDao.deleteById(id)
    }

    // --- Subtitle Import ---
    suspend fun importSrt(path: String, projectId: String): SubtitleItem? {
        val content = SubtitleFileUtil.readFile(path)
        val srtFile = SrtParser.parseSrt(content)

        if (srtFile.entries.isNotEmpty()) {
            val first = srtFile.entries.first()
            val item = SubtitleItem(
                projectId = projectId,
                indexNum = first.index,
                timestampStart = first.timestampStart,
                timestampEnd = first.timestampEnd,
                originalText = first.text,
                filePath = path,
                fileFormat = "srt"
            )
            _subtitleDao.insert(item)
            return item
        }
        return null
    }

    suspend fun importVtt(path: String, projectId: String): SubtitleItem? {
        val content = SubtitleFileUtil.readFile(path)
        val vttFile = VttParser.parseVtt(content)

        if (vttFile.entries.isNotEmpty()) {
            val first = vttFile.entries.first()
            val item = SubtitleItem(
                projectId = projectId,
                indexNum = 1,
                timestampStart = first.timestampStart,
                timestampEnd = first.timestampEnd,
                originalText = first.text,
                filePath = path,
                fileFormat = "vtt"
            )
            _subtitleDao.insert(item)
            return item
        }
        return null
    }

    // --- Subtitle Operations ---
    suspend fun updateSubtitleTranslation(id: String, translatedText: String) {
        _subtitleDao.updateTranslation(id, translatedText)
    }

    suspend fun deleteSubtitle(id: String) {
        _subtitleDao.deleteById(id)
    }

    // --- Batch Translation Support ---
    fun getSubtitlesNeedingTranslation(projectId: String): Flow<List<SubtitleItem>> {
        return _subtitleDao.getByProjectId(projectId)
            .map { items -> items.filter { it.translatedText.isBlank() } }
    }
}
