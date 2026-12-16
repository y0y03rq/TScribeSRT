package com.subtitle.format

import com.subtitle.model.subtitle.SubtitleItem
import java.util.Locale

object VttParser {
    private val tsRegex = Regex("([0-9]{2}):([0-9]{2}):([0-9]{2}),([0-9]{3}) *--> *([0-9]{2}):([0-9]{2}):([0-9]{2}),([0-9]{3})")

    fun parse(content: String, projectId: Long = 0L): List<SubtitleItem> {
        val cleaned = content.removePrefix("WEBVTT").trim()
        val result = mutableListOf<SubtitleItem>()
        val blocks = cleaned.split(Regex("\\r?\\n\\r?\\n"))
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
        val body = items.joinToString("\n\n") { item ->
            val text = if (useTranslated && !item.translatedText.isNullOrBlank()) {
                item.translatedText
            } else {
                item.originalText
            }
            "${formatMs(item.startMs)} --> ${formatMs(item.endMs)}\n$text"
        }
        return "WEBVTT\n\n$body"
    }

    private fun toMs(h: String, m: String, s: String, ms: String): Long =
        h.toLong() * 3600000L + m.toLong() * 60000L + s.toLong() * 1000L + ms.toLong()

    private fun formatMs(ms: Long): String {
        val h = ms / 3600000
        val m = (ms % 3600000) / 60000
        val s = (ms % 60000) / 1000
        val rem = ms % 1000
        return String.format(Locale.US, "%02d:%02d:%02d.%03d", h, m, s, rem)
    }
}
