package com.nammarailu.buddy.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.nammarailu.buddy.R
import com.nammarailu.buddy.ui.alarm.ActiveAlarmActivity
import com.nammarailu.buddy.util.Constants

class AlarmForegroundService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == Constants.ACTION_STOP_ALARM) {
            stopAlarmAndSelf()
            return START_NOT_STICKY
        }

        val trainNumber = intent?.getStringExtra(Constants.EXTRA_TRAIN_NUMBER).orEmpty()
        val destination = intent?.getStringExtra(Constants.EXTRA_DESTINATION_CODE).orEmpty()

        startForeground(Constants.ALARM_NOTIFICATION_ID, buildNotification(trainNumber, destination))
        acquireWakeLock()
        startAlarmSound()
        vibrate()
        launchFullScreenActivity(trainNumber, destination)
        return START_STICKY
    }

    private fun buildNotification(trainNumber: String, destination: String): android.app.Notification {
        val stopIntent = Intent(this, AlarmForegroundService::class.java).apply {
            action = Constants.ACTION_STOP_ALARM
        }
        val stopPi = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullScreen = Intent(this, ActiveAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(Constants.EXTRA_TRAIN_NUMBER, trainNumber)
            putExtra(Constants.EXTRA_DESTINATION_CODE, destination)
        }
        val fullScreenPi = PendingIntent.getActivity(
            this, 2, fullScreen,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, Constants.ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(getString(R.string.alarm_title))
            .setContentText(getString(R.string.alarm_content, destination))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setFullScreenIntent(fullScreenPi, true)
            .addAction(R.drawable.ic_stop, getString(R.string.stop_alarm), stopPi)
            .build()
    }

    private fun startAlarmSound() {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmForegroundService, uri)
                isLooping = true
                prepare()
                // Raise alarm stream volume so silent mode does not suppress
                (getSystemService(Context.AUDIO_SERVICE) as AudioManager).apply {
                    setStreamVolume(
                        AudioManager.STREAM_ALARM,
                        getStreamMaxVolume(AudioManager.STREAM_ALARM),
                        0
                    )
                }
                start()
            }
        }
    }

    private fun vibrate() {
        val pattern = longArrayOf(0, 800, 300, 400, 300, 800)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(VibratorManager::class.java)
            vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                v.vibrate(VibrationEffect.createWaveform(pattern, 0))
            else @Suppress("DEPRECATION") v.vibrate(pattern, 0)
        }
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "NammaRailu::AlarmWakeLock"
        ).apply { acquire(10 * 60 * 1000L) }
    }

    private fun launchFullScreenActivity(trainNumber: String, destination: String) {
        val i = Intent(this, ActiveAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(Constants.EXTRA_TRAIN_NUMBER, trainNumber)
            putExtra(Constants.EXTRA_DESTINATION_CODE, destination)
        }
        startActivity(i)
    }

    private fun stopAlarmAndSelf() {
        runCatching { mediaPlayer?.stop(); mediaPlayer?.release() }
        mediaPlayer = null
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            getSystemService(VibratorManager::class.java).defaultVibrator
        else @Suppress("DEPRECATION") getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(Constants.ALARM_NOTIFICATION_ID)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        runCatching { mediaPlayer?.release() }
    }

    companion object {
        fun trigger(context: Context, trainNumber: String, destination: String) {
            val i = Intent(context, AlarmForegroundService::class.java).apply {
                putExtra(Constants.EXTRA_TRAIN_NUMBER, trainNumber)
                putExtra(Constants.EXTRA_DESTINATION_CODE, destination)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                context.startForegroundService(i)
            else context.startService(i)
        }

        fun stop(context: Context) {
            val i = Intent(context, AlarmForegroundService::class.java).apply {
                action = Constants.ACTION_STOP_ALARM
            }
            context.startService(i)
        }
    }
}
