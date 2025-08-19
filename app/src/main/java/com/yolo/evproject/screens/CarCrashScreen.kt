package com.yolo.evproject.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.core.net.toUri

data class Mechanic(val name: String, val phone: String)

@Composable
fun CarCrashScreen(navController: NavController) {
    val context = LocalContext.current

    val mechanics = listOf(
        Mechanic("Mécanicien 1", "0123456789"),
        Mechanic("Mécanicien 2", "0987654321"),
        // Ajoutez d'autres mécaniciens ici
    )

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(mechanics) { mechanic ->
            MechanicCard(mechanic = mechanic) { phoneNumber ->
                makePhoneCall(context, phoneNumber)
            }
        }
    }
}

@Composable
fun MechanicCard(mechanic: Mechanic, onCallClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onCallClick(mechanic.phone) },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ajout de l'icône d'appel

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(text = mechanic.name)
                Text(text = mechanic.phone)
            }
            Icon(
                imageVector = Icons.Filled.Phone,
                contentDescription = "Appeler",
                modifier = Modifier.padding(end = 8.dp) // Espacement à droite de l'icône
            )
        }
    }
}

fun makePhoneCall(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = "tel:$phoneNumber".toUri()
    }
    context.startActivity(intent) // Lance l'appel
}