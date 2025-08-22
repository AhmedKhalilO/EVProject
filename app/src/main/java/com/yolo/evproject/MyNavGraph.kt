package com.yolo.evproject

import ChargingStationViewModel
import android.widget.Toast
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.yolo.evproject.screens.CarCrashScreen
import com.yolo.evproject.screens.EmergencyScreen
import com.yolo.evproject.screens.HomeScreen
import com.yolo.evproject.screens.LocationScreen
import com.yolo.evproject.screens.NotificationScreen
import com.yolo.evproject.screens.SettingsScreen
import com.yolo.evproject.screens.StationDetailsScreen
import com.yolo.evproject.viewmodel.BatteryViewModel
import kotlinx.coroutines.delay


@Composable
fun MyNavGraph(viewModel: ChargingStationViewModel = viewModel(),batteryViewModel: BatteryViewModel = viewModel(),navController: NavHostController) {
    NavHost(navController = navController, startDestination = "home_page") {
        composable(Constants.HOME_PAGE_ROUTE) { HomeScreen(navController = navController, batteryViewModel= batteryViewModel) }
        composable(Constants.CHARGE_PAGE_ROUTE) { LocationScreen(navController = navController) }
        composable(Constants.ACTIVITY_PAGE_ROUTE) { NotificationScreen() }
        //composable(Constants.EMERGENCY_PAGE_ROUTE) { SettingsScreen() }
        composable(Constants.EMERGENCY_PAGE_ROUTE) { EmergencyScreen(  onDismiss = { navController.popBackStack() }) }

        composable("settings") { SettingsScreen() }
        composable("faq") { SettingsScreen() }
        composable("contact_support") { SettingsScreen() }

        composable(
            route = "stationDetails/{stationId}",
            arguments = listOf(navArgument("stationId") { type = NavType.IntType })
        ) { backStackEntry ->
            val stationId = backStackEntry.arguments?.getInt("stationId") ?: -1
            val context = LocalContext.current

            // Charger la station
            LaunchedEffect(stationId) {
                viewModel.loadStationById(stationId)
            }

            when {
                viewModel.loadingStationDetails.value -> CircularProgressIndicator()
                viewModel.stationError.value != null -> {
                    Toast.makeText(context, viewModel.stationError.value, Toast.LENGTH_SHORT).show()
                    LaunchedEffect(Unit) {
                        delay(2000)
                        navController.popBackStack()
                    }
                }
                viewModel.selectedStation.value != null -> {
                    StationDetailsScreen(
                        station = viewModel.selectedStation.value!!,
                        navController = navController,
                        viewModel = viewModel
                    )
                }
                else -> {
                    Text("Aucune donnée disponible")
                }
            }
        }

        composable(Constants.CAR_CRASH) { CarCrashScreen(navController) }


    }
}

