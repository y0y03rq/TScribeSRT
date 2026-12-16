package com.subtitle.format

import com.subtitle.model.subtitle.SubtitleItem
import java.util.Locale

object SrtParser {
    private val tsRegex = Regex("([0-9]{2}):([0-9]{2}):([0-9]{2}),([0-9]{3}) *--> *([0-9]{2}):([0-9]{2}):([0-9]{2}),([0-9]{3})")

    fun parse(content: String, projectId: Long = 0L): List<SubtitleItem> {
        val result = mutableListOf<SubtitleItem>()
        val blocks = content.trim().split(Regex("\\r?\\n\\r?\\n"))
        blocks.forEachIndexed { idx, block ->
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val tsLineIndex = lines.indexOfFirst { tsRegex.containsMatchIn(it) }
            if (tsLineIndex != -1) {
                val match = tsRegex.find(lines[tsLineIndex]) ?: return@forEachIndexed
                val g = match.groupValues
                val startMs = toMs(g[1], g[2], g[3], g[4])
                val endMs = toMs(g[5], g[6], g[7], g[8])
                val text = lines.drop(tsLineIndex + 1).joinToString("\n")
                result.add(
                    SubtitleItem(
                        projectId = projectId,
                        indexNum = idx + 1,
                        startMs = startMs,
                        endMs = endMs,
                        originalText = text
                    )
                )
            }
        }
        return result
    }

    fun format(items: List<SubtitleItem>, useTranslated: Boolean = false): String {
        return items.mapIndexed { idx, item ->
            val text = if (useTranslated && !item.translatedText.isNullOrBlank()) {
                item.translatedText
            } else {
                item.originalText
            }
            "${idx + 1}\n${formatMs(item.startMs)} --> ${formatMs(item.endMs)}\n$text"
        }.joinToString("\n\n")
    }

    private fun toMs(h: String, m: String, s: String, ms: String): Long =
        h.toLong() * 3600000L + m.toLong() * 60000L + s.toLong() * 1000L + ms.toLong()

    private fun formatMs(ms: Long): String {
        val h = ms / 3600000
        val m = (ms % 3600000) / 60000
        val s = (ms % 60000) / 1000
        val rem = ms % 1000
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", h, m, s, rem)
    }
}
