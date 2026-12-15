package com.subtitle.format

data class SrtFile(
    val entries: List<SrtEntry>
)

data class SrtEntry(
    val index: Int,
    val timestampStart: String,
    val timestampEnd: String,
    val text: String
)

object SrtParser {
    fun parseSrt(content: String): SrtFile {
        val entries = mutableListOf<SrtEntry>()
        val lines = content.lines()
        var i = 0

        while (i < lines.size) {
            if (i >= lines.size) break
            val line = lines[i]
            // Check if line is a number (subtitle index)
            if (!line.isBlank() && line.all { it.isDigit() || it == '.' }) {
                val index = line.toIntOrNull()
                if (index != null && i + 1 < lines.size) {
                    i++ // move to timestamp line
                    val tsLine = lines[i]
                    val tsRegex = regex("""(\d{2}:\d{2}:\d{2},\d{3})\s-->\s(\d{2}:\d{2}:\d{2},\d{3})""")
                    val matcher = tsRegex.matchFrom(tsLine)
                    val tsStart = if (matcher.find()) matcher.group(1) else "00:00:00,000"
                    val tsEnd = if (matcher.find()) matcher.group(2) else "00:00:00,000"
                    i++

                    // Text block until blank line
                    val textBuilder = StringBuilder()
                    while (i < lines.size && !lines[i].isBlank()) {
                        textBuilder.append(lines[i] + "\n")
                        i++
                    }
                    val text = textBuilder.toString().trimIndent()

                    entries.add(SrtEntry(index!!, tsStart, tsEnd, text))
                } else {
                    i++
                }
            } else {
                i++
            }
        }

        return SrtFile(entries)
    }

    fun formatSrt(srtFile: SrtFile): String {
        return srtFile.entries.joinToString("\n") { entry ->
            "${entry.index}\n${entry.timestampStart} --> ${entry.timestampEnd}\n${entry.text.replace("\n", "\n")}\n"
        }
    }
}
