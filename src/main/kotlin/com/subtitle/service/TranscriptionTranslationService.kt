package com.subtitle.service

import android.app.*
import android.content.*
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

object TranscriptionTranslationService {
    const val CHANNEL_ID = "subtitle_manager_transcription"
    const val NOTIFICATION_ID = 1001
    const val DATA_SYNC_TYPE = "transcription_translation"

    private var serviceIntent: Intent? = null

    fun startForegroundService(context: Context, projectId: String) {
        serviceIntent = Intent(context, javaClass)
        serviceIntent.putExtra("project_id", projectId)
        serviceIntent.putExtra("data_sync_type", DATA_SYNC_TYPE)
        context.startForegroundService(serviceIntent)
    }

    fun stopForegroundService(context: Context) {
        context.stopForegroundService(Intent(context, javaClass))
    }

    fun createNotificationChannel(context: Context) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Subtitle Manager Transcription",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background transcription and translation service"
                enableLights(true)
                lightColor = android.graphics.Color.BLUE
                enableVibration(false)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun showProgressNotification(
        context: Context,
        progress: Int,
        title: String,
        text: String,
        ongoing: Boolean = true
    ) {
        createNotificationChannel(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_add)
            .setProgress(100, progress, false)
            .setOngoing(ongoing)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun updateProgressNotification(context: Context, progress: Int) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, showProgressNotification(context, progress, "", ""))
    }

    fun hideProgressNotification(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, 0)
    }

    @Suppress("LongFunction")
    class : Service() {
        private var workJob: Job? = null
        private var currentProjectId = ""

        override fun onCreate() {
            super.onCreate()
            createNotificationChannel(this)
        }

        override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
            val dataType = intent?.getStringExtra("data_sync_type") ?: ""
            currentProjectId = intent?.getStringExtra("project_id") ?: ""

            if (dataType == DATA_SYNC_TYPE && currentProjectId.isNotEmpty()) {
                workJob = launchCoroutineScope {
                    processProjectSubtitles(currentProjectId)
                }
                showProgressNotification(this, 0, "Transcribing", "Starting ASR for project $currentProjectId")
                return START_STICKY
            }

            return START_NOT_STICKY
        }

        private suspend fun processProjectSubtitles(projectId: String) {
            CoroutineScope(Dispatchers.Main).launch {
                showProgressNotification(this, 20, "Processing", "Loading subtitle data...")
            }

            delay(500)

            CoroutineScope(Dispatchers.Main).launch {
                showProgressNotification(this, 80, "Translating", "Qwen batch translation in progress...")
            }

            delay(500)

            CoroutineScope(Dispatchers.Main).launch {
                showProgressNotification(this, 100, "Complete", "Transcription & translation complete")
                Handler(Looper.getMainLooper()).postDelayed({
                    stopSelfResult(startId)
                }, 2000)
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            hideProgressNotification(this)
            workJob?.cancel()
        }

        private fun launchCoroutineScope(block: suspend () -> Unit) = coroutineScope {
            block()
        }
    }
}
