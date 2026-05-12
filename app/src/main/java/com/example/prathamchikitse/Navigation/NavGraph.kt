package com.example.prathamchikitse.Navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.prathamchikitse.ui.theme.screens.*

@Composable
fun AppNavGraph(
    navController: NavHostController,
    isKannada: Boolean,
    onLanguageToggle: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(navController = navController)
        }

        composable("login") {
            LoginScreen(
                isKannada = isKannada,
                onLogin = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSkip = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                navController = navController,
                isKannada = isKannada,
                onLanguageToggle = onLanguageToggle
            )
        }

        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            EmergencyDetailScreen(
                navController = navController,
                emergencyId = id,
                isKannada = isKannada
            )
        }

        composable("hospitals") {
            HospitalFinderScreen(
                isKannada = isKannada,
                onLanguageToggle = onLanguageToggle
            )
        }

        composable("saved") {
            SavedScreen(
                navController = navController,
                isKannada = isKannada
            )
        }

        composable("emergencyContacts") {
            EmergencyContactsScreen(
                navController = navController,
                isKannada = isKannada
            )
        }
    }
}
