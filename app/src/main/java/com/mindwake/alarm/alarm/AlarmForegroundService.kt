package com.mindwake.alarm.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.mindwake.alarm.R
import com.mindwake.alarm.ui.ringing.AlarmRingingActivity
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class AlarmForegroundService : Service() {

    private val isTonePlaying = AtomicBoolean(false)
    private var toneThread: Thread? = null
    private var audioTrack: AudioTrack? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopAlarmAndSelf()
                return START_NOT_STICKY
            }

            else -> {
                val label = intent?.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Wake Up!"
                val challengeType = intent?.getStringExtra(AlarmScheduler.EXTRA_CHALLENGE_TYPE) ?: "MATH"
                val difficulty = intent?.getStringExtra(AlarmScheduler.EXTRA_DIFFICULTY) ?: "MEDIUM"
                val challengeCount = intent?.getIntExtra(AlarmScheduler.EXTRA_CHALLENGE_COUNT, 1) ?: 1
                val vibrate = intent?.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true) ?: true

                createNotificationChannel()

                val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                    putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
                    putExtra(AlarmScheduler.EXTRA_CHALLENGE_TYPE, challengeType)
                    putExtra(AlarmScheduler.EXTRA_DIFFICULTY, difficulty)
                    putExtra(AlarmScheduler.EXTRA_CHALLENGE_COUNT, challengeCount)
                }

                val fullScreenPendingIntent = PendingIntent.getActivity(
                    this,
                    9001,
                    fullScreenIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(label)
                    .setContentText("Solve the wake-up challenge to stop the alarm")
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setOngoing(true)
                    .setAutoCancel(false)
                    .setFullScreenIntent(fullScreenPendingIntent, true)
                    .setContentIntent(fullScreenPendingIntent)
                    .build()

                startForeground(NOTIFICATION_ID, notification)
                startSound()
                if (vibrate) startVibration()

                runCatching { startActivity(fullScreenIntent) }
            }
        }
        return START_STICKY
    }

    private fun startSound() {
        stopSound()
        isTonePlaying.set(true)

        toneThread = Thread {
            runCatching {
                val sampleRate = 44100
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferSize = maxOf(minBuf, (sampleRate / 5) * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack = track
                track.play()

                val startTimeMs = System.currentTimeMillis()
                while (isTonePlaying.get()) {
                    val elapsedMs = System.currentTimeMillis() - startTimeMs
                    val progress = min(1f, elapsedMs / 40_000f)
                    val volume = 0.18f + (0.82f * progress)

                    when {
                        elapsedMs < 10_000L -> {
                            writeBeep(track, sampleRate, durationMs = 110, volume = volume)
                            writeSilence(track, sampleRate, durationMs = 890)
                        }

                        elapsedMs < 22_000L -> {
                            repeat(2) { i ->
                                if (!isTonePlaying.get()) return@repeat
                                writeBeep(track, sampleRate, durationMs = 95, volume = volume)
                                if (i == 0) writeSilence(track, sampleRate, durationMs = 85)
                            }
                            writeSilence(track, sampleRate, durationMs = 640)
                        }

                        elapsedMs < 36_000L -> {
                            repeat(4) { i ->
                                if (!isTonePlaying.get()) return@repeat
                                writeBeep(track, sampleRate, durationMs = 85, volume = volume)
                                if (i < 3) writeSilence(track, sampleRate, durationMs = 70)
                            }
                            writeSilence(track, sampleRate, durationMs = 360)
                        }

                        else -> {
                            writeBeep(track, sampleRate, durationMs = 75, volume = 1.0f)
                            writeSilence(track, sampleRate, durationMs = 60)
                        }
                    }
                }

                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }.apply {
            name = "MindWakeDigitalAlarmTone"
            start()
        }
    }

    private fun writeBeep(
        track: AudioTrack,
        sampleRate: Int,
        durationMs: Int,
        volume: Float,
        freqHz: Double = 2400.0
    ) {
        if (!isTonePlaying.get()) return
        val totalSamples = (sampleRate * durationMs) / 1000
        val fadeSamples = min(totalSamples / 4, (sampleRate * 4) / 1000)
        val samples = ShortArray(totalSamples)
        val peak = Short.MAX_VALUE * 0.9 * volume

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val wave = 0.82 * sin(2.0 * PI * freqHz * t) +
                0.18 * sin(2.0 * PI * (freqHz * 3.0) * t)

            val envelope = when {
                i < fadeSamples -> 0.5 * (1.0 - cos(PI * i / fadeSamples))
                i >= totalSamples - fadeSamples -> {
                    val remaining = totalSamples - 1 - i
                    0.5 * (1.0 - cos(PI * remaining / fadeSamples))
                }
                else -> 1.0
            }
            samples[i] = (wave * envelope * peak).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }

        if (isTonePlaying.get()) {
            track.write(samples, 0, samples.size)
        }
    }

    private fun writeSilence(track: AudioTrack, sampleRate: Int, durationMs: Int) {
        val chunkMs = 20
        val chunkSamples = (sampleRate * chunkMs) / 1000
        val silence = ShortArray(chunkSamples)
        var remaining = durationMs

        while (remaining > 0 && isTonePlaying.get()) {
            val writeLen = if (remaining >= chunkMs) {
                chunkSamples
            } else {
                (sampleRate * remaining) / 1000
            }
            if (writeLen > 0) {
                track.write(silence, 0, writeLen)
            }
            remaining -= chunkMs
        }
    }

    private fun startVibration() {
        stopVibration()
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 600, 400, 600, 800)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun stopSound() {
        isTonePlaying.set(false)
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
        runCatching { toneThread?.join(250) }
        toneThread = null
    }

    private fun stopVibration() {
        runCatching { vibrator?.cancel() }
        vibrator = null
    }

    private fun stopAlarmAndSelf() {
        stopSound()
        stopVibration()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopSound()
        stopVibration()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "MindWake Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Full-screen alarm alerts with wake-up challenges"
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_START = "com.mindwake.alarm.ACTION_START"
        const val ACTION_STOP = "com.mindwake.alarm.ACTION_STOP"
        private const val CHANNEL_ID = "mindwake_alarm_channel"
        private const val NOTIFICATION_ID = 4201
    }
}
