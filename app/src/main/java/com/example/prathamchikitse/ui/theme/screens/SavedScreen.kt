package com.example.prathamchikitse.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.prathamchikitse.data.BookmarkManager
import com.example.prathamchikitse.data.EmergencyRepository
import com.example.prathamchikitse.ui.components.EmergencyCard

@Composable
fun SavedScreen(
    navController: NavController,
    isKannada: Boolean
) {
    val context = LocalContext.current
    val emergencyRepository = remember { EmergencyRepository(context) }
    val bookmarkManager = remember { BookmarkManager(context) }

    val savedEmergencies = remember {
        val bookmarkedIds = bookmarkManager.getBookmarkedIds()
        emergencyRepository.getAllEmergencies().filter { it.id in bookmarkedIds }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (isKannada) "ಉಳಿಸಲಾಗಿದೆ" else "Saved Items",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB71C1C)
                )
            }
        }
    ) { padding ->
        if (savedEmergencies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(
                    text = if (isKannada) "ಇನ್ನೂ ಏನನ್ನೂ ಉಳಿಸಲಾಗಿಲ್ಲ" else "No saved items yet",
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                items(savedEmergencies) { emergency ->
                    EmergencyCard(
                        emergency = emergency,
                        isKannada = isKannada,
                        onClick = { navController.navigate("detail/${emergency.id}") }
                    )
                }
            }
        }
    }
}
