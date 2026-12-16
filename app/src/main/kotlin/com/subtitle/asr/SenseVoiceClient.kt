package com.subtitle.asr

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException

class SenseVoiceClient(
    private val endpointUrl: String,
    private val apiKey: String = ""
) {
    private val client = OkHttpClient()

    suspend fun transcribe(audioFile: File): String = withContext(Dispatchers.IO) {
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                audioFile.name,
                audioFile.asRequestBody("audio/*".toMediaType())
            )
            .build()

        val requestBuilder = Request.Builder()
            .url(endpointUrl)
            .post(body)
        if (apiKey.isNotBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $apiKey")
        }

        client.newCall(requestBuilder.build()).execute().use { response ->
            if (!response.isSuccessful) throw IOException("ASR failed: HTTP ${response.code}")
            response.body?.string().orEmpty()
        }
    }
}
