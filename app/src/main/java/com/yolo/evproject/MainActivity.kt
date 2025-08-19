package com.yolo.evproject

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.yolo.evproject.ui.theme.EVProjectTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            EVProjectTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navController = rememberNavController()

    val items = listOf(
        NavItemState(
            label = "Home",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        NavItemState(
            label = "Charge",
            selectedIcon = Icons.Filled.LocationOn,
            unselectedIcon = Icons.Outlined.LocationOn
        ),
        NavItemState(
            label = "Activity",
            selectedIcon = Icons.AutoMirrored.Filled.List,
            unselectedIcon = Icons.AutoMirrored.Outlined.List
        ),
        NavItemState(
            label = "Emergency",
            selectedIcon = Icons.Filled.Call,
            unselectedIcon = Icons.Outlined.Call
        )
    )

    // Etat pour l'index sélectionné dans BottomNav
    var navBarState by remember { mutableIntStateOf(0) }

    // On observe la route actuelle et on met à jour navBarState
    val currentBackStackEntry by navController.currentBackStackEntryFlow.collectAsStateWithLifecycle(null)
    LaunchedEffect(currentBackStackEntry) {
        navBarState = when (currentBackStackEntry?.destination?.route) {
            Constants.HOME_PAGE_ROUTE -> 0
            Constants.CHARGE_PAGE_ROUTE -> 1
            Constants.ACTIVITY_PAGE_ROUTE -> 2
            Constants.EMERGENCY_PAGE_ROUTE -> 3
            else -> 0
        }
    }
    val context = LocalContext.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen || navBarState != 1,
        drawerContent = {
            ModalDrawerSheet {
                // Header avec nom utilisateur
                Text(
                    text = "Bonjour, Ahmed Khalil",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                Divider()
                Spacer(Modifier.height(8.dp))

                val drawerItems = listOf("Settings", "FAQ", "Contact support")
                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            when (item) {
                                "Settings" -> {

                                    val intent =
                                        Intent(Settings.ACTION_SETTINGS) // paramètres généraux
                                    // Pour les paramètres de localisation : Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                    context.startActivity(intent)
                                }
                                "FAQ" -> navController.navigate("faq")
                                "Contact support" -> navController.navigate("contact_support")
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("EV Project") },
              /*      navigationIcon = {
                        IconButton(onClick = {
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Menu")
                        }
                    }*/

                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isOpen) drawerState.close() else drawerState.open()
                            }
                        }) { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Menu") }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = navBarState == index,
                            onClick = {
                                navBarState = index
                                when (index) {
                                    0 -> navController.navigate(Constants.HOME_PAGE_ROUTE) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    1 -> navController.navigate(Constants.CHARGE_PAGE_ROUTE) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    2 -> navController.navigate(Constants.ACTIVITY_PAGE_ROUTE) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    3 -> navController.navigate(Constants.EMERGENCY_PAGE_ROUTE) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (navBarState == index) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(text = item.label)
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                MyNavGraph(navController = navController)
            }
        }
    }
}