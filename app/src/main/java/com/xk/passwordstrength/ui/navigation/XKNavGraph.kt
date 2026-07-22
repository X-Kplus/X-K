package com.xk.passwordstrength.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.xk.passwordstrength.ui.screens.about.AboutScreen
import com.xk.passwordstrength.ui.screens.generator.GeneratorScreen
import com.xk.passwordstrength.ui.screens.history.HistoryScreen
import com.xk.passwordstrength.ui.screens.home.HomeScreen
import com.xk.passwordstrength.ui.screens.settings.SettingsScreen

@Composable
fun XKNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = XKRoute.Home.route) {
        composable(XKRoute.Home.route) {
            HomeScreen(
                onNavigateToGenerator = { navController.navigate(XKRoute.Generator.route) }
            )
        }
        composable(XKRoute.Generator.route) {
            GeneratorScreen()
        }
        composable(XKRoute.History.route) {
            HistoryScreen()
        }
        composable(XKRoute.Settings.route) {
            SettingsScreen()
        }
        composable(XKRoute.About.route) {
            AboutScreen()
        }
    }
}
