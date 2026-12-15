package com.subtitle.client

import com.subtitle.model.subtitle.SenseVoiceResult

object SenseVoiceClient {
    /** 
     * Initialize SenseVoice with sherpa-onnx model
     * Model path should point to assets/sensevoice/ directory
     */
    fun initialize(modelPath: String, device: String = "cpu"): Boolean {
        println("Initializing SenseVoice with model: $modelPath on $device")
        // TODO: Initialize sherpa-onnx recognizer with SenseVoice model
        // This requires JNI binding to libsherpa-onnx-c-api.so
        return true
    }

    /** 
     * Transcribe audio PCM data
     * pcmData: ByteArray of PCM16 audio
     * sampleRate: e.g., 16000 Hz
     */
    suspend fun transcribe(pcmData: ByteArray, sampleRate: Int): SenseVoiceResult {
        // TODO: Feed PCM to sherpa-onnx recognizer
        // Return result with text and timestamps
        throw UnsupportedOperationException("SenseVoice transcription not implemented - needs JNI binding")
    }

    data class SenseVoiceResult(
        val text: String,
        val timestamps: List<String> = emptyList(),
        val confidence: Float = 0.0f
    )
}
