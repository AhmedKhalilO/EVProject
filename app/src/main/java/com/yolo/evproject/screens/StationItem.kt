package com.yolo.evproject.screens

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yolo.evproject.dao.ChargingStation

@Composable
fun StationItem(station: ChargingStation) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {


        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = station.AddressInfo?.Title ?: "Nom inconnu",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = station.AddressInfo?.Latitude.toString(),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = station.AddressInfo?.Longitude.toString(),
                style = MaterialTheme.typography.titleSmall
            )
            Text(text = station.AddressInfo?.AddressLine1 ?: "Adresse inconnue")
            station.AddressInfo?.Town?.let {
                Text(text = it)
            }
        }
    }
}