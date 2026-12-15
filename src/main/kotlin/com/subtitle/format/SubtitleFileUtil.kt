package com.subtitle.format

import android.content.Context
import android.widget.Toast
import java.io.File
import java.io.IOException

object SubtitleFileUtil {
    fun importSrtFile(content: String, context: Context): SrtFile = SrtParser.parseSrt(content)

    fun importVttFile(content: String, context: Context): VttFile = VttParser.parseVtt(content)

    fun exportSrtFile(srtFile: SrtFile, context: Context): String {
        val file = File(context.cacheDir, "subtitle_${System.currentTimeMillis()}.srt")
        file.writeText(SrtParser.formatSrt(srtFile))
        return file.absolutePath
    }

    fun exportVttFile(vttFile: VttFile, context: Context): String {
        val file = File(context.cacheDir, "subtitle_${System.currentTimeMillis()}.vtt")
        file.writeText(VttParser.formatVtt(vttFile))
        return file.absolutePath
    }

    fun readFile(path: String): String = File(path).readText()

    fun writeFile(path: String, content: String) {
        File(path).writeText(content, java.nio.charset.StandardCharsets.UTF_8)
    }

    fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
