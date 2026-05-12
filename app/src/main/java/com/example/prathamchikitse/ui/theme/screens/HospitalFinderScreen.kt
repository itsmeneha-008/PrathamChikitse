package com.example.prathamchikitse.ui.theme.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prathamchikitse.data.HospitalViewModel
import com.example.prathamchikitse.ui.theme.components.DistrictDropdown

import com.example.prathamchikitse.ui.theme.components.HospitalCard

@Composable
fun HospitalFinderScreen(
    isKannada: Boolean,
    onLanguageToggle: () -> Unit,
    viewModel: HospitalViewModel = viewModel()
) {
    val context = LocalContext.current
    val hospitals by viewModel.hospitals.collectAsState()
    val currentDistrict by viewModel.currentDistrict.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val districts = listOf("Tumakuru", "Mysuru", "Bengaluru", "Mandya", "Hassan")
    var selectedDistrict by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    // Update selected district when GPS detects it
    LaunchedEffect(currentDistrict) {
        if (currentDistrict != null) {
            selectedDistrict = currentDistrict!!
        }
    }

    // Permission Launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            viewModel.detectLocationAndDistrict()
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isKannada) "ಆಸ್ಪತ್ರೆ ಹುಡುಕುವವನು" else "Hospital Finder",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB71C1C)
                )

                Surface(
                    modifier = Modifier
                        .clickable { onLanguageToggle() }
                        .border(1.dp, Color(0xFFB71C1C), CircleShape),
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Text(
                        text = if (isKannada) "KN" else "EN",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = Color(0xFFB71C1C),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // GPS Detect Button
            item {
                Button(
                    onClick = {
                        val hasFineLocation = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val hasCoarseLocation = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasFineLocation || hasCoarseLocation) {
                            viewModel.detectLocationAndDistrict()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C))
                ) {
                    Icon(Icons.Default.LocationOn, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isKannada) "ನನ್ನ ಸ್ಥಳವನ್ನು ಬಳಸಿ" else "Use My Location (GPS)")
                }
            }

            // Info Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isKannada) "ನಿಮ್ಮ ಜಿಲ್ಲೆಯ ನೋಂದಾಯಿತ ವೈದ್ಯಕೀಯ ಸೌಲಭ್ಯಗಳ ಆಫ್‌ಲೈನ್ ಪಟ್ಟಿ ಇದು." else "This is an offline list of registered medical facilities in your district.",
                            fontSize = 13.sp,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            // District Selection
            item {
                DistrictDropdown(
                    districts = districts,
                    selectedDistrict = selectedDistrict,
                    onDistrictSelected = { 
                        selectedDistrict = it
                        viewModel.loadHospitals(it)
                    }
                )
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    placeholder = { Text(if (isKannada) "ಆಸ್ಪತ್ರೆಗಳನ್ನು ಹುಡುಕಿ..." else "Search hospitals...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFB71C1C))
                    }
                }
            }

            // Filtered results
            val filteredHospitals = if (searchQuery.isEmpty()) hospitals 
                                     else hospitals.filter { it.name.contains(searchQuery, ignoreCase = true) }

            items(filteredHospitals) { hospital ->
                HospitalCard(hospital = hospital, isKannada = isKannada)
            }
        }
    }
}
