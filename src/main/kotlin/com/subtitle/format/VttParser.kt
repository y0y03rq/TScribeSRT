package com.subtitle.format

data class VttFile(
    val entries: List<VttEntry>
)

data class VttEntry(
    val id: String,
    val timestampStart: String,
    val timestampEnd: String,
    val text: String
)

object VttParser {
    fun parseVtt(content: String): VttFile {
        val entries = mutableListOf<VttEntry>()
        val lines = content.lines()
        var i = 0

        // Skip WEBVTT header
        if (lines.isNotEmpty() && lines.first() == "WEBVTT") {
            i = 1
        }

        while (i < lines.size - 2) {
            val tsLine = lines[i]
            val tsRegex = regex("""(\d{2}:\d{2}:\d{2}\.\d{3})\s-->\s(\d{2}:\d{2}:\d{2}\.\d{3})""")
            val matcher = tsRegex.matchFrom(tsLine)

            if (matcher.find()) {
                val tsStart = matcher.group(1)
                val tsEnd = matcher.group(2)
                i++

                // Text lines until blank
                val textBuilder = StringBuilder()
                while (i < lines.size && !lines[i].isBlank()) {
                    textBuilder.append(lines[i] + "\n")
                    i++
                }
                val text = textBuilder.toString().trimIndent()

                entries.add(VttEntry(
                    id = "$tsStart --> $tsEnd",
                    timestampStart = tsStart,
                    timestampEnd = tsEnd,
                    text = text
                ))
            } else {
                i++
            }
        }

        return VttFile(entries)
    }

    fun formatVtt(vttFile: VttFile): String {
        val sb = StringBuilder()
        sb.append("WEBVTT\n")
        vttFile.entries.forEach { entry ->
            sb.append("${entry.id}\n")
            sb.append("${entry.timestampStart} --> ${entry.timestampEnd}\n")
            sb.append("${entry.text.replace("\n", "\n")}\n\n")
        }
        return sb.toString()
    }
}
