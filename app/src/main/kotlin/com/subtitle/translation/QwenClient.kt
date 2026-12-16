package com.subtitle.translation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

data class QwenConfig(
    val apiKey: String,
    val baseUrl: String = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions",
    val model: String = "qwen-turbo"
)

class QwenClient(private val config: QwenConfig) {
    private val client = OkHttpClient()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun translate(text: String, targetLang: String = "Thai"): String = withContext(Dispatchers.IO) {
        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", "Translate the subtitle text into $targetLang accurately and naturally."))
            put(JSONObject().put("role", "user").put("content", text))
        }
        val bodyJson = JSONObject()
            .put("model", config.model)
            .put("messages", messages)
            .toString()

        val request = Request.Builder()
            .url(config.baseUrl)
            .addHeader("Authorization", "Bearer ${config.apiKey}")
            .post(bodyJson.toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Translation failed: HTTP ${response.code}")
            val respBody = response.body?.string().orEmpty()
            val json = JSONObject(respBody)
            json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        }
    }
}
