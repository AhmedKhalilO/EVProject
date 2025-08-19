package com.yolo.evproject.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
/*    Column(
        modifier = modifier.fillMaxSize().background(Color(0xFF2196F3)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Settings Screen", fontSize = 40.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }*/

    Scaffold() {
        Box(modifier = Modifier.fillMaxSize()) {
            //MyGoogleMap(emptyList(),)
        }
    }
}