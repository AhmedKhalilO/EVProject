package com.yolo.evproject.screens

import ChargingStationViewModel
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yolo.evproject.dao.ChargingStation
import com.yolo.evproject.dao.Connection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailsScreen(
    station: ChargingStation,
    navController: NavController,
    viewModel: ChargingStationViewModel,
    modifier: Modifier = Modifier
) {

    LaunchedEffect(station.ID) {
        Log.e("StationDetails", "Station ID: ${station.ID}")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails de la station") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Retour")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { /* Logique de réservation */ },
                icon = { Icon(Icons.Default.EvStation, "Réserver") },
                text = { Text("Réserver") }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
        ) {
            // Section Adresse
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Adresse", tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = station.AddressInfo?.Title ?: "Station de recharge",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = buildString {
                            append(station.AddressInfo?.AddressLine1 ?: "")
                            station.AddressInfo?.AddressLine2?.let {
                                if (it.isNotBlank()) append(", $it")
                            }
                            append("\n${station.AddressInfo?.Town ?: ""}")
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Section Connecteurs
            Text(
                text = "⚡ Connecteurs disponibles",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(16.dp)
            )

            station.Connections?.forEach { connection ->
                ConnectionCard(connection = connection)
            }

            // Section Infos complémentaires
            Text(
                text = "ℹ️ Informations",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(16.dp)
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow(
                        icon = Icons.Default.Person,
                        label = "Opérateur",
                        value = station.OperatorInfo?.Title ?: "Inconnu"
                    )
                    InfoRow(
                        icon = Icons.Default.Euro,
                        label = "Tarif",
                        value = station.UsageCost ?: "Non spécifié"
                    )
                    InfoRow(
                        icon = Icons.Default.Power,
                        label = "Puissance max",
                        value = (station.Connections
                            ?.maxByOrNull { it.PowerKW ?: 0.0 }
                            ?.PowerKW?.toString() ?: "?") + " kW"
                    )
                }
            }
        }
    }
}

@Composable
fun ConnectionCard(connection: Connection) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = "Connecteur",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = connection.ConnectionType?.Title ?: "Type inconnu",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = connection.CurrentType?.Title ?: "",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = "${connection.PowerKW ?: "?"} kW",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.padding(end = 16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Column {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(text = value, style = MaterialTheme.typography.bodySmall)
        }
    }
}
