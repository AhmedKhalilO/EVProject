package com.yolo.evproject.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import kotlin.math.max
import kotlin.math.min

class BatterySimulationService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var isCharging = false
    private var batteryLevel = 25

    companion object {
        const val CHANNEL_ID = "BatterySimulationChannel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START_CHARGING = "START_CHARGING"
        const val ACTION_STOP_CHARGING = "STOP_CHARGING"

        fun createStartIntent(context: Context): Intent {
            return Intent(context, BatterySimulationService::class.java).apply {
                action = ACTION_START_CHARGING
            }
        }

        fun createStopIntent(context: Context): Intent {
            return Intent(context, BatterySimulationService::class.java).apply {
                action = ACTION_STOP_CHARGING
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()

        val notification = buildNotification()

        // ✅ CORRECTION : Utilisation correcte du foregroundServiceType
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            startForeground(NOTIFICATION_ID, notification)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        when (intent?.action) {
            ACTION_START_CHARGING -> startCharging()
            ACTION_STOP_CHARGING -> stopCharging()
            else -> startBatterySimulation()
        }

        return START_STICKY
    }

    private fun startBatterySimulation() {
        serviceScope.launch {
            while (isActive) {
                delay(30000)

                if (!isCharging) {
                    batteryLevel = max(0, batteryLevel - 1)
                    if (batteryLevel <= 20) {
                        showLowBatteryNotification()
                    }
                }

                updateNotification()
                broadcastBatteryLevel()
            }
        }
    }

    private fun startCharging() {
        if (isCharging) return
        isCharging = true

        serviceScope.launch {
            while (batteryLevel < 100 && isCharging && isActive) {
                delay(10000)
                batteryLevel = min(100, batteryLevel + 2)
                updateNotification()
                broadcastBatteryLevel()
            }
            isCharging = false
        }
    }

    private fun stopCharging() {
        isCharging = false
        updateNotification()
        broadcastBatteryLevel()
    }

    private fun buildNotification(): Notification {
        val title = if (isCharging) "⚡ Charge en cours" else "🔋 Niveau de batterie"
        val text = if (isCharging) "$batteryLevel% (En charge)" else "$batteryLevel%"

        val startIntent = createStartIntent(this)
        val stopIntent = createStopIntent(this)

        val startPending = PendingIntent.getService(
            this, 0, startIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopPending = PendingIntent.getService(
            this, 1, stopIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_media_play,
                    "Démarrer",
                    startPending
                ).build()
            )
            .addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_media_pause,
                    "Arrêter",
                    stopPending
                ).build()
            )
            .setProgress(100, batteryLevel, false)
            .build()
    }

    private fun updateNotification() {
        val notification = buildNotification()
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun showLowBatteryNotification() {
        // ✅ Afficher seulement si batterie <= 20% et pas en charge
        if (batteryLevel <= 20 && !isCharging) {
            val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("⚠️ Batterie faible")
                .setContentText("Niveau critique: $batteryLevel% - Branchez votre véhicule")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(2001, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "État de la batterie",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Affiche l'état de charge de la batterie du véhicule"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun broadcastBatteryLevel() {
        try {
            val intent = Intent("com.yolo.evproject.BATTERY_UPDATE").apply {
                putExtra("battery_level", batteryLevel)
                putExtra("is_charging", isCharging)
            }
            // ✅ Ajoutez le package pour plus de sécurité
            intent.setPackage(getApplicationContext().packageName)
            sendBroadcast(intent)

            // Log pour debug
            println("📡 Broadcast envoyé: $batteryLevel%, charging: $isCharging")
        } catch (e: Exception) {
            println("❌ Erreur broadcast: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}