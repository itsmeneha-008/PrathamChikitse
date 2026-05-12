package com.example.prathamchikitse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.prathamchikitse.Navigation.AppNavGraph
import com.example.prathamchikitse.ui.theme.PrathamChikitseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isKannada by remember { mutableStateOf(false) }

            PrathamChikitseTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                val mainScreens = listOf("home", "hospitals", "saved", "emergencyContacts")
                val shouldShowBottomBar = currentDestination?.route in mainScreens

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (shouldShowBottomBar) {
                            BottomBar(
                                navController = navController,
                                isKannada = isKannada
                            )
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavGraph(
                            navController = navController,
                            isKannada = isKannada,
                            onLanguageToggle = { isKannada = !isKannada }
                        )
                    }
                }
            }
        }
    }
}

sealed class BottomNavItem(
    val route: String,
    val titleEn: String,
    val titleKn: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", "ಮನೆ", Icons.Default.Home)
    object Hospitals : BottomNavItem("hospitals", "Hospitals", "ಆಸ್ಪತ್ರೆ", Icons.Default.LocalHospital)
    object Saved : BottomNavItem("saved", "Saved", "ಸೇವ್ ಮಾಡಲಾಗಿದೆ", Icons.Default.Bookmark)
    object Contacts : BottomNavItem("emergencyContacts", "Contacts", "ಸಂಪರ್ಕಗಳು", Icons.Default.Call)
}

@Composable
fun BottomBar(navController: androidx.navigation.NavHostController, isKannada: Boolean) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Hospitals,
        BottomNavItem.Saved,
        BottomNavItem.Contacts
    )

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        items.forEach { item ->
            val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true

            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.titleEn) },
                label = {
                    Text(
                        text = if (isKannada) item.titleKn else item.titleEn,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
