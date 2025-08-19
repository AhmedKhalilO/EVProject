package com.yolo.evproject.screens

import ChargingStationViewModel
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.yolo.evproject.Constants
import com.yolo.evproject.dao.ChargingStation
import com.yolo.evproject.screens.openGoogleMaps
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: ChargingStationViewModel = viewModel()
) {
   // val stations by viewModel.stations

    val stations = viewModel.stations

    val currentLocation by viewModel.currentLocation

    val isLoading by viewModel.loadingStations

    val context = LocalContext.current





    LaunchedEffect(Unit) {
        viewModel.startLocationUpdates()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Bonjour 👋", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.Place,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Autour de vous", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { /* Notifications */ }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 🔎 Barre de recherche
            //  SearchBar()

            Spacer(Modifier.height(16.dp))

            // 🔋 État du véhicule
            VehicleStatusCard(
                model = "Tesla Model 3",
                batteryLevel = 78,
                range = 320
            )

            Spacer(Modifier.height(16.dp))

            // ⚡ Actions rapides
            QuickActionsSection(navController, context,currentLocation)

            Spacer(Modifier.height(16.dp))

            // 📊 Statistiques
            StationStatsSection(stations.value)

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize() // Remplit tout l'espace disponible
                    .wrapContentSize(Alignment.Center) // Centre le contenu
            ) {
                // ⭐ Stations proches
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    NearbyStationsSection(
                        stations = remember(stations, currentLocation) {
                            if (currentLocation == null || stations.value.isEmpty()) emptyList()
                            else stations.value.sortedBy { station ->
                                calculateDistance(
                                    currentLocation!!.latitude,
                                    currentLocation!!.longitude,
                                    station.AddressInfo?.Latitude ?: 0.0,
                                    station.AddressInfo?.Longitude ?: 0.0
                                )
                            }.take(3)
                        },
                        currentLocation = currentLocation
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 🛟 Carte d'urgence
            EmergencyCard(
                onEmergencyClick = { /* navController.navigate("emergency") */ }
            )
        }
    }
}

/* ---------- Sections principales ---------- */

@Composable
private fun SearchBar() {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Rechercher une station ou une adresse") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        enabled = false
    )
}

@Composable
private fun VehicleStatusCard(
    model: String,
    batteryLevel: Int,
    range: Int
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "Votre véhicule",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    model,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.BatteryChargingFull,
                        contentDescription = "Batterie",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "$batteryLevel%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "$range km restants",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickActionsSection(
    navController: NavController,
    context: Context,
    currentLocation: Location?
) {
    Column {
        Text("Actions rapides", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickAction(
                label = "Voir la carte",
                icon = Icons.Outlined.Map,
                modifier = Modifier.weight(1f),
                onClick = { openGoogleMaps(context = context,currentLocation!!.latitude ?: 0.0, currentLocation!!.longitude ?: 0.0) },
            )
/*            QuickAction(
                label = "Historique",
                icon = Icons.Outlined.History,
                onClick = { navController.navigate("history") },
                modifier = Modifier.weight(1f)
            )*/
            QuickAction(
                label = "Car Crash",
                icon = Icons.Filled.CarCrash,
                onClick = { navController.navigate(Constants.CAR_CRASH) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}


@Composable
private fun StationStatsSection(stations: List<ChargingStation>) {

    val availableCount = remember(stations) { countAvailableStations(stations) }
    val occupiedCount = remember(stations) { countOccupiedStations(stations) }
    val fastChargingCount = remember(stations) { countFastChargingStations(stations) }

    Column {
        Text(
            "Résumé à proximité",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(title = "Disponibles", value = "$availableCount", modifier = Modifier.weight(1f))
            StatCard(title = "Occupées", value = "$occupiedCount",    modifier = Modifier.weight(1f))
            StatCard(title = "Rapides (DC)", value = "$fastChargingCount",    modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun NearbyStationsSection(
    stations: List<ChargingStation>,
    currentLocation: Location? // Ajout du paramètre currentLocation
) {

    Column {
        Text(
            "Stations à proximité",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))

        if (stations.isEmpty()) {
            Text(
                "Aucune station disponible",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            stations.forEach { station ->
                StationListItem(
                    name = station.AddressInfo?.Title ?: "Station inconnue",
                    area = listOfNotNull(
                        station.AddressInfo?.AddressLine1,
                        station.AddressInfo?.Town
                    ).joinToString(", "),
                    status = station.StatusType?.Title ?: "Inconnu",
                    power = station.Connections?.get(0)?.PowerKW.toString() ?: "Puissance inconnue",
                    distance = station.AddressInfo?.let { addressInfo ->
                        addressInfo.Latitude?.let { lat ->
                            addressInfo.Longitude?.let { lon ->
                                "%.1f km".format(
                                    calculateDistance(
                                        currentLocation?.latitude ?: 0.0,
                                        currentLocation?.longitude ?: 0.0,
                                        lat,
                                        lon
                                    )
                                )
                            }
                        } ?: "Distance inconnue"
                    } ?: "Distance inconnue"
                )
            }
        }
    }
}

/* ---------- Composants réutilisables ---------- */

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .height(84.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(88.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp,18.dp,12.dp,18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StationListItem(
    name: String,
    area: String,
    status: String,
    power: String,
    distance: String
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.EvStation, contentDescription = null)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusPill(status)
                }
                Text(
                    area,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.ElectricBolt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(power, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        distance,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "disponible" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) to MaterialTheme.colorScheme.primary
        "occupée", "occupee" -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f) to MaterialTheme.colorScheme.error
        "rapide" -> Color(0xFF2DB24A).copy(alpha = 0.12f) to Color(0xFF2DB24A)
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            status,
            style = MaterialTheme.typography.labelSmall,
            color = fg
        )
    }
}

@Composable
private fun EmergencyCard(onEmergencyClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.PhoneInTalk, contentDescription = null)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Besoin d'aide ?",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Lancez un appel d'urgence ou contactez le support.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onEmergencyClick) {
                Text("Ouvrir")
            }
        }
    }
}



// Fonction pour calculer la distance entre deux points
fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadius = 6371.0 // Rayon de la Terre en km

    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)

    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))

    return earthRadius * c
}

fun countAvailableStations(stations: List<ChargingStation>): Int {
    return stations.count { station ->
        station.StatusType?.IsOperational == true
    }
}

fun countOccupiedStations(stations: List<ChargingStation>): Int {
    return stations.count { station ->
        station.StatusType?.IsOperational == false
    }
}

fun countFastChargingStations(stations: List<ChargingStation>): Int {
    return stations.count { station ->
        station.Connections?.any { connection ->
            connection.PowerKW?.let { it >= 50 } ?: false // DC rapide généralement > 50kW
        } ?: false
    }
}

fun openGoogleMaps(context: Context, latitude: Double, longitude: Double) {
    val uri = "geo:$latitude,$longitude"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    intent.setPackage("com.google.android.apps.maps") // Assure que c'est Google Maps
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}
