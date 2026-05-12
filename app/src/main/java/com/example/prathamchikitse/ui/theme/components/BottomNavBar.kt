package com.example.prathamchikitse.ui.theme.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavBar(navController: NavController, isKannada: Boolean) {
    val items = listOf(
        Triple("home", if (isKannada) "ಮುಖಪುಟ" else "Home", Icons.Default.Home),
        Triple("hospitals", if (isKannada) "ಆಸ್ಪತ್ರೆಗಳು" else "Nearby", Icons.Default.LocationOn),
        Triple("saved", if (isKannada) "ಉಳಿಸಲಾಗಿದೆ" else "Saved", Icons.Default.Star),
        Triple("emergencyContacts", if (isKannada) "ತುರ್ತು" else "Emergency", Icons.Default.Call)
    )

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color(0xFFB71C1C)
    ) {
        val navBackStackEntry = navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry.value?.destination?.route

        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFB71C1C),
                    selectedTextColor = Color(0xFFB71C1C),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFFDECEA)
                )
            )
        }
    }
}
