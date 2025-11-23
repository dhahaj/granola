package com.granola.notes.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.granola.notes.MainActivity
import com.granola.notes.R
import java.io.File
import java.io.IOException

class RecordingService : Service() {

    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var isRecording = false
    private var isPaused = false
    private var startTime: Long = 0
    private var pauseTime: Long = 0
    private var totalPausedDuration: Long = 0

    private val binder = RecordingBinder()

    inner class RecordingBinder : Binder() {
        fun getService(): RecordingService = this@RecordingService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_RECORDING -> startRecording(intent.getStringExtra(EXTRA_MEETING_ID))
            ACTION_PAUSE_RECORDING -> pauseRecording()
            ACTION_RESUME_RECORDING -> resumeRecording()
            ACTION_STOP_RECORDING -> stopRecording()
        }
        return START_STICKY
    }

    fun startRecording(meetingId: String?): String? {
        if (isRecording) return null

        try {
            val recordingsDir = File(filesDir, "recordings").apply { mkdirs() }
            val fileName = "meeting_${meetingId ?: System.currentTimeMillis()}.m4a"
            recordingFile = File(recordingsDir, fileName)

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(recordingFile?.absolutePath)
                prepare()
                start()
            }

            isRecording = true
            isPaused = false
            startTime = System.currentTimeMillis()
            totalPausedDuration = 0

            startForeground(NOTIFICATION_ID, createNotification())
            return recordingFile?.absolutePath

        } catch (e: IOException) {
            e.printStackTrace()
            stopSelf()
            return null
        }
    }

    fun pauseRecording() {
        if (!isRecording || isPaused) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            mediaRecorder?.pause()
            isPaused = true
            pauseTime = System.currentTimeMillis()
            updateNotification()
        }
    }

    fun resumeRecording() {
        if (!isRecording || !isPaused) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            mediaRecorder?.resume()
            totalPausedDuration += System.currentTimeMillis() - pauseTime
            isPaused = false
            updateNotification()
        }
    }

    fun stopRecording(): String? {
        if (!isRecording) return null

        val filePath = recordingFile?.absolutePath

        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        mediaRecorder = null
        isRecording = false
        isPaused = false

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()

        return filePath
    }

    fun getRecordingDuration(): Long {
        if (!isRecording) return 0
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - startTime - totalPausedDuration
        if (isPaused) {
            return elapsed - (currentTime - pauseTime)
        }
        return elapsed
    }

    fun isCurrentlyRecording(): Boolean = isRecording
    fun isCurrentlyPaused(): Boolean = isPaused

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recording Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows ongoing recording status"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle(getString(R.string.recording_notification_title))
        .setContentText(if (isPaused) "Paused" else getString(R.string.recording_notification_text))
        .setSmallIcon(android.R.drawable.ic_btn_speak_now)
        .setOngoing(true)
        .setContentIntent(createPendingIntent())
        .build()

    private fun updateNotification() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification())
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onDestroy() {
        if (isRecording) {
            stopRecording()
        }
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "RecordingChannel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START_RECORDING = "com.granola.notes.START_RECORDING"
        const val ACTION_PAUSE_RECORDING = "com.granola.notes.PAUSE_RECORDING"
        const val ACTION_RESUME_RECORDING = "com.granola.notes.RESUME_RECORDING"
        const val ACTION_STOP_RECORDING = "com.granola.notes.STOP_RECORDING"

        const val EXTRA_MEETING_ID = "meeting_id"
    }
}
