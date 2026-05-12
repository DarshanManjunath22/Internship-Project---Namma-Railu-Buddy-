package com.nammarailu.buddy

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.nammarailu.buddy.data.local.AppDatabase
import com.nammarailu.buddy.data.prefs.UserPrefs
import com.nammarailu.buddy.data.remote.FirebasePlatformSource
import com.nammarailu.buddy.data.repository.TrainRepository
import com.nammarailu.buddy.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NammaRailuApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var database: AppDatabase
    lateinit var trainRepository: TrainRepository
    lateinit var userPrefs: UserPrefs
    lateinit var platformSource: FirebasePlatformSource

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Firebase init is safe even without google-services.json; RTDB calls will simply fail gracefully.
        runCatching {
            FirebaseApp.initializeApp(this)
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        }

        database = AppDatabase.getInstance(this)
        trainRepository = TrainRepository(database)
        userPrefs = UserPrefs(this)
        platformSource = FirebasePlatformSource()

        appScope.launch { trainRepository.seedIfEmpty() }

        createAlarmChannel()
    }

    private fun createAlarmChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                Constants.ALARM_CHANNEL_ID,
                Constants.ALARM_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Fires when you're approaching your destination station."
                enableVibration(true)
                setBypassDnd(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        lateinit var instance: NammaRailuApp
            private set
    }
}
