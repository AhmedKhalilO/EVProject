// ChargingStationScreen.kt
package com.yolo.evproject.screens

import ChargingStationViewModel
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.IntentSender
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.rememberCameraPositionState

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ChargingStationScreen(viewModel: ChargingStationViewModel = viewModel(), navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val stations by viewModel.stations
    val gpsEnabled by viewModel.gpsEnabled
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    var myPosition by remember { mutableStateOf<LatLng?>(null) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(48.8566, 2.3522), // Valeur par défaut (Paris)
            12f
        )
    }

    val permissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    // Flag pour afficher le dialog Compose si la pop-up système n'est pas resolvable
    var showEnableGpsDialog by remember { mutableStateOf(false) }

    // Launcher pour la pop-up système (StartIntentSenderForResult)
    val intentSenderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // user accepted -> refresh gps status and fetch location
            viewModel.checkGpsStatus()
            viewModel.startLocationUpdates()
            moveCameraToCurrentLocation(fusedLocationClient, cameraPositionState) { location ->
                myPosition = location
            }
        } else {
            // user canceled -> show manual dialog
            showEnableGpsDialog = true
        }
    }


    // Helper local pour vérifier settings et lancer la résolution si possible
    fun checkLocationSettingsAndMaybeResolve() {
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 1000L
        ).setMinUpdateIntervalMillis(500L).build()

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true)

        val client = LocationServices.getSettingsClient(context)
        val task = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            // Settings ok -> refresh and fetch
            viewModel.checkGpsStatus()
            viewModel.startLocationUpdates()
            moveCameraToCurrentLocation(fusedLocationClient, cameraPositionState) { location ->
                myPosition = location
            }
        }

        task.addOnFailureListener { exc ->
            if (exc is ResolvableApiException) {
                try {
                    // Lancer la pop-up système (IntentSender)
                    val intentSender: IntentSender = exc.resolution.intentSender
                    intentSenderLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                } catch (e: Exception) {
                    // fallback
                    showEnableGpsDialog = true
                }
            } else {
                // Non résoluble automatiquement -> afficher le dialog manuel
                showEnableGpsDialog = true
            }
        }
    }

    // Observer lifecycle pour rafraîchir le statut GPS au retour (ON_RESUME)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkGpsStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Demande permission au premier affichage si nécessaire
    LaunchedEffect(Unit) {
        if (!permissionState.status.isGranted) {
            permissionState.launchPermissionRequest()
        } else {
            // si déjà accordée, on vérifie immédiatement les settings
            checkLocationSettingsAndMaybeResolve()
        }
    }

    // Si la permission vient d'être accordée -> lancer la vérification settings
    LaunchedEffect(permissionState.status.isGranted) {
        if (permissionState.status.isGranted) {
            checkLocationSettingsAndMaybeResolve()
        }
    }

    // UI : cas selon permission / GPS / données
    Column {
        when {
            !permissionState.status.isGranted -> {
                Text("Permission localisation requise")
                Button(onClick = { permissionState.launchPermissionRequest() }) {
                    Text("Autoriser")
                }
            }
            !gpsEnabled -> {
                Text("GPS désactivé. Veuillez l'activer.")
                Button(onClick = {
                    // on réessaie la résolution système (ou ouvre les paramètres si non résoluble)
                    checkLocationSettingsAndMaybeResolve()
                }) {
                    Text("Activer GPS")
                }
            }
            else -> {
                Text("Stations de recharge proches", style = MaterialTheme.typography.headlineSmall)
                if (stations.isEmpty()) {
                    Text("Chargement ou aucune station trouvée.")
                } else {


                        Box(modifier = Modifier.fillMaxSize()) {
                            MyGoogleMap(stations = stations, cameraPositionState = cameraPositionState, myPosition = myPosition ,navController = navController)
                        }

                }
            }
        }
    }

    // Dialog Compose de secours si on ne peut pas lancer la pop-up système
    if (showEnableGpsDialog) {
        AlertDialog(
            onDismissRequest = { showEnableGpsDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    // ouvrir la page paramètres pour activer manuellement la localisation
                    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                    showEnableGpsDialog = false
                }) { Text("Ouvrir les paramètres") }
            },
            dismissButton = {
                TextButton(onClick = { showEnableGpsDialog = false }) { Text("Annuler") }
            },
            title = { Text("GPS requis") },
            text = { Text("Veuillez activer la localisation (GPS) pour utiliser cette fonctionnalité.") }
        )
    }
}

@SuppressLint("MissingPermission")
private fun moveCameraToCurrentLocation(
    fusedLocationClient: FusedLocationProviderClient,
    cameraPositionState: CameraPositionState,
    onLocationRetrieved: (LatLng) -> Unit
) {
    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
        location?.let {
            val latLng = LatLng(it.latitude, it.longitude)
            cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 14f)
            onLocationRetrieved(latLng)
        }
    }
}




