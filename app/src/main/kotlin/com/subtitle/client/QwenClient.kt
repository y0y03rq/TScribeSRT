package com.subtitle.client

import com.subtitle.model.subtitle.TranslationResult
import okhttp3.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll

object QwenClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor { level ->
        println("Qwen API Log: $it")
    }
        .addInterceptor(loggingInterceptor)
        .build()

    data class Config(
        val baseUrl: String,
        val apiKey: String,
        val modelName: String = "qwen-2.5-32b-instruct"
    )

    private var currentConfig: Config? = null

    fun setConfig(config: Config) {
        currentConfig = config
    }

    /** 
     * Batch translate subtitle texts
     * texts: list of subtitle text strings to translate
     * Returns list of translated texts preserving order
     */
    suspend fun batchTranslate(texts: List<String>): List<String> {
        currentConfig ?: throw IllegalStateException("Qwen config not set. Call setConfig() first.")

        val translateEndpoint = "${currentConfig.baseUrl}/v1/chat/completions"

        val messages = texts.map { text ->
            mapOf(
                "role" to "user",
                "content" to """Translate this subtitle text to English while preserving the exact meaning and context. 
                Output ONLY the translated text, nothing else. No timestamps, no indices.
                Original: "$text" """
            )
        }

        val requestBody = JSONObject().apply {
            put("model", currentConfig.modelName)
            put("messages", messages)
            put("temperature", 0.3)
            put("top_p", 0.9)
        }

        val jsonRequest = Request.Builder()
            .url(translateEndpoint)
            .post(Request.Body.create(
                requestBody.toString(),
                mediaType = MediaType.get("application/json; charset=utf-8")
            ))
            .build()

        suspendCancellableCoroutine { cont ->
            client.newCall(jsonRequest).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    println("Qwen request failed: ${e.message}")
                    cont.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    if (!response.isSuccessful) {
                        println("Qwen response error: ${response.code}")
                        cont.resumeWithException(Exception("Qwen API error: ${response.code}"))
                        return
                    }

                    val responseBody = response.body?.string() ?: run {
                        cont.resumeWithException(Exception("Empty response"))
                        return@enqueue
                    }

                    try {
                        val json = JSONObject(responseBody)
                        val choices = json.getJSONArray("choices")
                        val results = mutableListOf<String>()

                        for (i in 0 until choices.length()) {
                            val choice = choices.getJSONObject(i)
                            val message = choice.getJSONObject("message")
                            val content = message.getString("content")
                            results.add(content)
                        }

                        cont.resume(results)
                    } catch (e: Exception) {
                        println("Qwen response parse error: ${e.message}")
                        cont.resumeWithException(e)
                    }
                }
            })
        }
    }

    /** 
     * Translate single subtitle text
     */
    suspend fun translate(text: String): String = batchTranslate(listOf(text)).first()

    data class TranslationResult(
        val original: String,
        val translated: String,
        val success: Boolean
    )
}
