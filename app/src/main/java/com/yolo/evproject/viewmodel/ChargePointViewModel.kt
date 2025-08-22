import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

class ChargingStationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChargingStationRepository()

    val loadingStations = mutableStateOf(false)
    val stations = mutableStateOf<List<ChargingStation>>(emptyList())
    val gpsEnabled = mutableStateOf(false)
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)
    val selectedStation = mutableStateOf<ChargingStation?>(null)

    val stationError = mutableStateOf<String?>(null)
    val loadingStationDetails = mutableStateOf(false)

    val currentLocation = mutableStateOf<Location?>(null)

    // Nouvelles variables pour le géocodage
    val currentAddress = mutableStateOf("")
    val geocodingError = mutableStateOf<String?>(null)
    val isGeocoding = mutableStateOf(false)

    // Cache pour éviter le géocodage répétitif
    private var lastGeocodedLat: Double = 0.0
    private var lastGeocodedLng: Double = 0.0
    private val GEOCODING_DISTANCE_THRESHOLD = 0.001 // ~100m

/*    val vehicleBatteryLevel = mutableStateOf(90) // Niveau initial
    val vehicleRange = mutableStateOf(320) // Autonomie initiale en km
    val isCharging = mutableStateOf(false)
    val chargingTimeRemaining = mutableStateOf(0) // Temps restant en minutes
    private var batterySimulationJob: Job? = null*/

    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            currentLocation.value = locationResult.lastLocation
            loadStations(locationResult.lastLocation!!.latitude, locationResult.lastLocation!!.longitude)

            // Ajout du géocodage
            locationResult.lastLocation?.let { location ->
                if (shouldGeocodeLocation(location)) {
                    getAddressFromLocation(location)
                    lastGeocodedLat = location.latitude
                    lastGeocodedLng = location.longitude
                }
            }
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
        fusedLocationClient.removeLocationUpdates(locationCallback)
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
                selectedStation.value = result
                if (result == null) {
                    stationError.value = "Station non trouvée"
                }
            } catch (e: Exception) {
                stationError.value = "Erreur: ${e.message}"
            } finally {
                loadingStationDetails.value = false
            }
        }
    }

    /**
     * Obtient l'adresse à partir des coordonnées GPS
     */
    fun getAddressFromLocation(location: Location) {
        isGeocoding.value = true
        geocodingError.value = null

        viewModelScope.launch {
            try {
                val address = withContext(Dispatchers.IO) {
                    geocodeLocation(location)
                }
                currentAddress.value = address
            } catch (e: Exception) {
                geocodingError.value = "Erreur géocodage: ${e.message}"
                currentAddress.value = formatCoordinates(location)
            } finally {
                isGeocoding.value = false
            }
        }
    }

    /**
     * Géocodage asynchrone
     */
    private fun geocodeLocation(location: Location): String {
        return try {
            val context = getApplication<Application>()
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses: List<Address>? = geocoder.getFromLocation(
                location.latitude,
                location.longitude,
                1
            )

            addresses?.firstOrNull()?.let { address ->
                buildFormattedAddress(address)
            } ?: formatCoordinates(location)
        } catch (e: Exception) {
            formatCoordinates(location)
        }
    }

    /**
     * Construit une adresse formatée
     */
    private fun buildFormattedAddress(address: Address): String {
        val parts = mutableListOf<String>()

        // Rue et numéro
        val street = listOfNotNull(
            address.thoroughfare,
            address.subThoroughfare
        ).joinToString(" ")
        if (street.isNotBlank()) parts.add(street)

        // Code postal et ville
        val city = listOfNotNull(
            address.postalCode,
            address.locality
        ).joinToString(" ")
        if (city.isNotBlank()) parts.add(city)

        // Pays
        address.countryName?.let {
            if (it.isNotBlank()) parts.add(it)
        }

        return if (parts.isNotEmpty()) {
            parts.joinToString(", ")
        } else {
            "Adresse non disponible"
        }
    }

    /**
     * Formatage de secours des coordonnées
     */
    private fun formatCoordinates(location: Location): String {
        return "Position: ${"%.6f".format(location.latitude)}, ${"%.6f".format(location.longitude)}"
    }

    /**
     * Détermine si une nouvelle localisation mérite un géocodage
     */
    private fun shouldGeocodeLocation(newLocation: Location): Boolean {
        return (abs(newLocation.latitude - lastGeocodedLat) > GEOCODING_DISTANCE_THRESHOLD ||
                abs(newLocation.longitude - lastGeocodedLng) > GEOCODING_DISTANCE_THRESHOLD)
    }

    /**
     * Force un nouveau géocodage de la position actuelle
     */
    fun refreshAddress() {
        currentLocation.value?.let {
            getAddressFromLocation(it)
        }
    }

    /**
     * Nettoyage des ressources
     */
    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
        //batterySimulationJob?.cancel()
    }



}