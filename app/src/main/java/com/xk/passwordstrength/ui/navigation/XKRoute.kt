package com.xk.passwordstrength.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.xk.passwordstrength.R

sealed class XKRoute(val route: String) {
    data object Home : XKRoute("home")
    data object Generator : XKRoute("generator")
    data object History : XKRoute("history")
    data object Settings : XKRoute("settings")
    data object About : XKRoute("about")
}

data class BottomNavItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

val bottomNavItems: List<BottomNavItem> = listOf(
    BottomNavItem(XKRoute.Home.route, R.string.nav_home, Icons.Outlined.Analytics),
    BottomNavItem(XKRoute.Generator.route, R.string.nav_generator, Icons.Outlined.Apps),
    BottomNavItem(XKRoute.History.route, R.string.nav_history, Icons.Outlined.History),
    BottomNavItem(XKRoute.Settings.route, R.string.nav_settings, Icons.Outlined.Settings),
    BottomNavItem(XKRoute.About.route, R.string.nav_about, Icons.Outlined.Info)
)
