package dev.dotscreen.callscreening.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.dotscreen.callscreening.ui.history.HistoryScreen
import dev.dotscreen.callscreening.ui.home.HomeScreen
import dev.dotscreen.callscreening.ui.rules.RulesScreen
import dev.dotscreen.callscreening.ui.theme.DotScreenTheme

private sealed class Dest(val route: String, val label: String) {
    data object Home : Dest("home", "Screen")
    data object History : Dest("history", "History")
    data object Rules : Dest("rules", "Rules")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DotScreenTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DotScreenNavRoot()
                }
            }
        }
    }
}

@Composable
private fun DotScreenNavRoot() {
    val navController = rememberNavController()
    val destinations = listOf(Dest.Home, Dest.History, Dest.Rules)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                destinations.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {},
                        label = { Text(dest.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Dest.Home.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Dest.Home.route) { HomeScreen() }
            composable(Dest.History.route) { HistoryScreen() }
            composable(Dest.Rules.route) { RulesScreen() }
        }
    }
}
