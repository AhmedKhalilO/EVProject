package com.yolo.evproject.viewmodel

import android.app.Application
import android.content.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.yolo.evproject.service.BatterySimulationService

class BatteryViewModel(application: Application) : AndroidViewModel(application) {

    private val _batteryLevel = MutableStateFlow(25)
    val batteryLevel: StateFlow<Int> = _batteryLevel

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging

    private val _range = MutableStateFlow(280) // 70 * 4
    val range: StateFlow<Int> = _range

    private val _showChargingAnimation = MutableStateFlow(false)
    val showChargingAnimation: StateFlow<Boolean> = _showChargingAnimation

    // ✅ Receiver pour écouter les broadcasts du service
    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.yolo.evproject.BATTERY_UPDATE") {
                val level = intent.getIntExtra("battery_level", 70)
                val charging = intent.getBooleanExtra("is_charging", false)
                updateBattery(level, charging)
            }
        }
    }

    init {
        // ✅ Enregistrer le receiver au démarrage du ViewModel
        val filter = IntentFilter("com.yolo.evproject.BATTERY_UPDATE")
        try {
            ContextCompat.registerReceiver(
                getApplication(),
                batteryReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (e: Exception) {
            // Log l'erreur si besoin
            println("Erreur enregistrement receiver: ${e.message}")
        }
    }

    fun updateBattery(level: Int, charging: Boolean) {
        val wasCharging = _isCharging.value
        _batteryLevel.value = level
        _isCharging.value = charging
        _range.value = calculateRange(level)

        // ✅ Animation seulement si on commence à charger
        if (charging && !wasCharging) {
            _showChargingAnimation.value = true
        } else if (!charging) {
            _showChargingAnimation.value = false
        }
    }

    fun startCharging(context: Context) {
        val intent = BatterySimulationService.createStartIntent(context)
        ContextCompat.startForegroundService(context, intent)
        _showChargingAnimation.value = true
        _isCharging.value = true
    }

    fun stopCharging(context: Context) {
        val intent = BatterySimulationService.createStopIntent(context)
        ContextCompat.startForegroundService(context, intent)
        _showChargingAnimation.value = false
        _isCharging.value = false
    }

    override fun onCleared() {
        super.onCleared()
        // ✅ Désenregistrer le receiver quand le ViewModel est détruit
        try {
            getApplication<Application>().unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            // Ignorer si déjà désenregistré
        }
    }

    private fun calculateRange(batteryLevel: Int): Int {
        return batteryLevel * 4
    }

    fun shouldShowLowBatteryWarning(): Boolean {
        return _batteryLevel.value <= 20 && !_isCharging.value
    }

    fun getBatteryStatus(): String {
        return when {
            _batteryLevel.value <= 10 -> "🔴 Critique"
            _batteryLevel.value <= 20 -> "🟠 Faible"
            _batteryLevel.value <= 50 -> "🟡 Moyen"
            else -> "🟢 Bon"
        }
    }

    fun resetChargingAnimation() {
        _showChargingAnimation.value = false
    }

}