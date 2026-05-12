package com.example.prathamchikitse.ui.theme.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.prathamchikitse.data.EmergencyRepository
import com.example.prathamchikitse.ui.components.EmergencyCard

@Composable
fun HomeScreen(
    navController: NavController,
    isKannada: Boolean,
    onLanguageToggle: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { EmergencyRepository(context) }
    var searchQuery by remember { mutableStateOf("") }

    val emergencies = remember(searchQuery) {
        val all = repository.getAllEmergencies()
        if (searchQuery.isEmpty()) all
        else all.filter {
            it.titleEn.contains(searchQuery, ignoreCase = true) ||
                    it.titleKn.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pratham-Chikitse",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                // Language Toggle Pill
                Surface(
                    modifier = Modifier
                        .clickable { onLanguageToggle() }
                        .border(1.dp, Color(0xFFE0E0E0), CircleShape),
                    shape = CircleShape,
                    color = Color(0xFFF5F5F5)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (!isKannada) Color(0xFFB71C1C) else Color.Transparent,
                                    CircleShape
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "EN",
                                color = if (!isKannada) Color.White else Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    if (isKannada) Color(0xFFB71C1C) else Color.Transparent,
                                    CircleShape
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "KN",
                                color = if (isKannada) Color.White else Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    placeholder = {
                        Text(if (isKannada) "ತುರ್ತು ಸಹಾಯಕ್ಕಾಗಿ ಹುಡುಕಿ..." else "Search for emergency help...")
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF5F5F5),
                        unfocusedContainerColor = Color(0xFFF5F5F5),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFB71C1C)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = if (isKannada) "ತಕ್ಷಣದ ತುರ್ತು ಪರಿಸ್ಥಿತಿಯೇ?" else "Immediate Emergency?",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Call 108", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { navController.navigate("hospitals") },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (isKannada) "ಆಸ್ಪತ್ರೆ" else "Hospital", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { navController.navigate("emergencyContacts") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFB71C1C)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB71C1C))
                ) {
                    Text(
                        text = if (isKannada) "ತುರ್ತು ಸಂಪರ್ಕಗಳು ಮತ್ತು ಸ್ಥಳ" else "Emergency Contacts & GPS",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Text(
                    text = if (isKannada) "ಪ್ರಥಮ ಚಿಕಿತ್ಸಾ ಮಾರ್ಗದರ್ಶಿಗಳು" else "First Aid Guides",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
                )
            }

            items(emergencies) { emergency ->
                EmergencyCard(
                    emergency = emergency,
                    isKannada = isKannada,
                    onClick = { navController.navigate("detail/${emergency.id}") }
                )
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}
