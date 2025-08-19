package com.yolo.evproject.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.LatLng
import com.yolo.evproject.dao.ChargingStation
import com.yolo.evproject.R
@Composable
fun MyGoogleMap(stations: List<ChargingStation>, cameraPositionState: CameraPositionState, myPosition: LatLng?, navController: NavController) {

    val context = LocalContext.current


    // Convertir drawable en BitmapDescriptor
/*    fun bitmapDescriptorFromVector(context: android.content.Context, resId: Int) =
        BitmapDescriptorFactory.fromBitmap(
            (ContextCompat.getDrawable(context, resId) as BitmapDrawable)
                .bitmap
        )*/

    fun bitmapDescriptorFromVector(context: Context, resId: Int, widthPx: Int, heightPx: Int): BitmapDescriptor {
        // Récupérer le Drawable vectoriel
        val vectorDrawable: Drawable = ContextCompat.getDrawable(context, resId)!!

        // Définir la taille voulue
        vectorDrawable.setBounds(0, 0, widthPx, heightPx)

        // Créer un Bitmap de la taille souhaitée
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Dessiner le drawable dans le Bitmap
        vectorDrawable.draw(canvas)

        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        properties = MapProperties(isMyLocationEnabled = true),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = true,
            scrollGesturesEnabled = true
        ),
        cameraPositionState = cameraPositionState
    ) {

        myPosition?.let { pos ->
            Marker(
                state = MarkerState(position = pos),
                icon = bitmapDescriptorFromVector(context, R.drawable.car2,90,120),
                title = "Ma position"
            )
        }
        // Parcourir la liste des stations
        stations.forEach { station ->
            // Vérifier que les coordonnées existent
            station.AddressInfo?.let { addressInfo ->
                // Créer un LatLng à partir des coordonnées de la station
                val position: LatLng = addressInfo.Latitude?.let { addressInfo.Longitude?.let { longitude -> LatLng(it, longitude) } }!!

                // Ajouter un marqueur pour cette station
                Marker(
                    state = MarkerState(position = position),
                    title = addressInfo.Title ?: "Station de recharge",
                    snippet = addressInfo.AddressLine1 ?: "Adresse non disponible",
                    icon = bitmapDescriptorFromVector(context, R.drawable.charging_station,90,120),
                    onInfoWindowClick = {
                        navController.navigate("stationDetails/${station.ID}")
                    }
                /*    onClick = {
                        navController.navigate("stationDetails/${station.ID}")
                        true
                    }*/
                )
            }
        }
    }
}

