import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.ActivityCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.yolo.evproject.dao.ChargingStation
import com.yolo.evproject.repository.ChargingStationRepository
import kotlinx.coroutines.launch

class ChargingStationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChargingStationRepository()

    val loadingStations = mutableStateOf(false)
    val stations = mutableStateOf<List<ChargingStation>>(emptyList())
    val gpsEnabled = mutableStateOf(false)
   // private var locationCallback: LocationCallback? = null
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)
    val selectedStation = mutableStateOf<ChargingStation?>(null)

    val stationError = mutableStateOf<String?>(null)
    val loadingStationDetails = mutableStateOf(false)

    val currentLocation = mutableStateOf<Location?>(null)

    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            currentLocation.value = locationResult.lastLocation
            loadStations(locationResult.lastLocation!!.latitude, locationResult.lastLocation!!.longitude)
        }
    }

    /**
     * Vérifie si le GPS est activé
     */
    fun checkGpsStatus() {
        val locationManager = getApplication<Application>()
            .getSystemService(Context.LOCATION_SERVICE) as LocationManager
        gpsEnabled.value = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    /**
     * Demande à l'utilisateur d'activer le GPS si désactivé
     */
    fun checkAndEnableGps(context: Context, onGpsEnabled: () -> Unit) {
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 1000
        ).build()

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true)

        val client: SettingsClient = LocationServices.getSettingsClient(context)
        val task = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            gpsEnabled.value = true
            onGpsEnabled()
        }

        task.addOnFailureListener { e ->
            if (e is ResolvableApiException) {
                try {
                    e.startResolutionForResult(context as Activity, 1001)
                } catch (sendEx: IntentSender.SendIntentException) {
                    sendEx.printStackTrace()
                }
            }
        }
    }

    /**
     * Lance les mises à jour continues de la localisation
     */
    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        val context = getApplication<Application>()
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 30000 // toutes les 30 secondes
        ).build()

/*        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val location = locationResult.lastLocation ?: return
                loadStations(location.latitude, location.longitude)
            }
        }*/

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    /**
     * Arrête les mises à jour GPS (économie batterie)
     */
    fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
    }

    /**
     * Charge les stations pour des coordonnées données
     */
     fun loadStations(latitude: Double, longitude: Double) {

        viewModelScope.launch {
            loadingStations.value = true
            val result = repository.fetchChargePoints(latitude, longitude)
            stations.value = result
            loadingStations.value = false
        }

    }
    fun loadStationById(stationId: Int) {
        viewModelScope.launch {
            loadingStationDetails.value = true
            stationError.value = null

            try {
                val result = repository.fetchStationDetails(stationId)
               // Log.e("kamatcho", "Result from repo = $result")
                selectedStation.value = result
                if (result == null) {
                    stationError.value = "Station non trouvée"
                }
            } catch (e: Exception) {
               // Log.e("kamatcho", "Exception: ${e.message}")
                stationError.value = "Erreur: ${e.message}"
            } finally {
                loadingStationDetails.value = false
            }
        }
    }

}
