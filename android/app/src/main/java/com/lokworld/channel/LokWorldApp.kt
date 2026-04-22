package com.lokworld.channel

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.lokworld.channel.data.local.PetDatabase
import com.lokworld.channel.data.remote.ApiClient

class LokWorldApp : Application() {

    lateinit var database: PetDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Initialize database
        database = PetDatabase.getInstance(this)

        // Create notification channel for float window service
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "lok_world_float_window"
        const val NOTIFICATION_ID = 1001

        lateinit var instance: LokWorldApp
            private set

        fun getApiService() = ApiClient.apiService
    }
}
