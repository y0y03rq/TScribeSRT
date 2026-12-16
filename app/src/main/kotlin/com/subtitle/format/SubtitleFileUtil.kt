package com.subtitle.format

import android.content.Context
import android.widget.Toast
import com.subtitle.model.subtitle.SubtitleItem
import java.io.File

object SubtitleFileUtil {
    fun exportSrt(context: Context, items: List<SubtitleItem>, fileName: String, useTranslated: Boolean = false): File {
        val file = File(context.getExternalFilesDir(null), "$fileName.srt")
        file.writeText(SrtParser.format(items, useTranslated))
        Toast.makeText(context, "Saved: ${file.name}", Toast.LENGTH_SHORT).show()
        return file
    }

    fun exportVtt(context: Context, items: List<SubtitleItem>, fileName: String, useTranslated: Boolean = false): File {
        val file = File(context.getExternalFilesDir(null), "$fileName.vtt")
        file.writeText(VttParser.format(items, useTranslated))
        Toast.makeText(context, "Saved: ${file.name}", Toast.LENGTH_SHORT).show()
        return file
    }
}
