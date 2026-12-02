package com.flightwatch.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flightwatch.app.ui.FlightViewModel
import com.flightwatch.app.ui.screens.AddFlightScreen
import com.flightwatch.app.ui.screens.FlightDetailScreen
import com.flightwatch.app.ui.screens.HistoryScreen
import com.flightwatch.app.ui.screens.HomeScreen
import com.flightwatch.app.ui.screens.SettingsScreen
import com.flightwatch.app.ui.theme.FlightWatchTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FlightViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            FlightWatchTheme {
                FlightWatchNavHost(viewModel)
            }
        }
    }
}

@Composable
fun FlightWatchNavHost(viewModel: FlightViewModel) {
    val navController = rememberNavController()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!viewModel.hasApiKey()) {
            navController.navigate("settings")
        }
    }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onAddFlight = { navController.navigate("add") },
                onOpenFlight = { id -> navController.navigate("detail/$id") },
                onOpenHistory = { navController.navigate("history") },
                onOpenSettings = { navController.navigate("settings") }
            )
        }
        composable("settings") {
            SettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable("add") {
            AddFlightScreen(
                viewModel = viewModel,
                onDone = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "detail/{flightId}",
            arguments = listOf(navArgument("flightId") { type = NavType.LongType })
        ) { backStackEntry ->
            val flightId = backStackEntry.arguments?.getLong("flightId") ?: 0L
            FlightDetailScreen(
                flightId = flightId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("history") {
            HistoryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
    }
}
