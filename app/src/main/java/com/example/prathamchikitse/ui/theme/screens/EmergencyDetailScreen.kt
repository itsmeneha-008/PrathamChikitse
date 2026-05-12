package com.example.prathamchikitse.ui.theme.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.prathamchikitse.R
import com.example.prathamchikitse.data.BookmarkManager
import com.example.prathamchikitse.data.EmergencyRepository
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EmergencyDetailScreen(
    navController: NavController,
    emergencyId: String,
    isKannada: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val repository = remember { EmergencyRepository(context) }
    val bookmarkManager = remember { BookmarkManager(context) }

    val emergency = remember { repository.getEmergencyById(emergencyId) } ?: return

    val steps = if (isKannada) emergency.stepsKn else emergency.stepsEn
    val dos = if (isKannada) emergency.dosKn else emergency.dosEn
    val donts = if (isKannada) emergency.dontsKn else emergency.dontsEn

    val pagerState = rememberPagerState(pageCount = { steps.size })

    var isTtsOn by remember { mutableStateOf(false) }
    var tts: TextToSpeech? by remember { mutableStateOf(null) }

    var ttsReady by remember { mutableStateOf(false) }
    var ttsKannadaSupported by remember { mutableStateOf(true) }

    // Image mapping function
    fun getEmergencyImage(title: String): Int {
        return when (title.lowercase()) {
            "snake bite" -> R.drawable.snake_bite
            "heart attack" -> R.drawable.heart_attack
            "fracture" -> R.drawable.fracture
            "electric shock" -> R.drawable.electric_shock
            "cpr" -> R.drawable.cpr
            "bleeding" -> R.drawable.bleeding
            "stroke" -> R.drawable.stroke
            "fainting" -> R.drawable.fainting
            "diabetes (sugar)" -> R.drawable.diabetes
            "gastric pain" -> R.drawable.gastric_pain
            else -> R.drawable.ic_launcher_foreground
        }
    }

    // Initialize TTS properly with Kannada support check
    DisposableEffect(isKannada) {
        ttsReady = false

        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {

                val result = tts?.setLanguage(
                    if (isKannada) Locale("kn", "IN") else Locale.US
                )

                ttsKannadaSupported = !(result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED)

                // Fallback if Kannada not supported
                if (isKannada && !ttsKannadaSupported) {
                    tts?.language = Locale.US
                }

                ttsReady = true
            }
        }

        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    // Speak current step when page changes
    LaunchedEffect(pagerState.currentPage, isTtsOn, isKannada, ttsReady) {
        if (isTtsOn && ttsReady) {
            tts?.speak(
                steps[pagerState.currentPage],
                TextToSpeech.QUEUE_FLUSH,
                null,
                null
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isKannada) emergency.titleKn else emergency.titleEn) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { bookmarkManager.toggleBookmark(emergency.id) }) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Bookmark",
                            tint = if (bookmarkManager.isBookmarked(emergency.id))
                                Color(0xFFB71C1C)
                            else
                                Color.Gray
                        )
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // Emergency Image Banner
            item {
                Image(
                    painter = painterResource(id = getEmergencyImage(emergency.titleEn)),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop
                )
            }

            // Title + Emoji icon
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${emergency.icon}  ${if (isKannada) emergency.titleKn else emergency.titleEn}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB71C1C)
                    )
                }
            }

            // Step Instructions Pager
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                    Text(
                        text = if (isKannada) "ಹಂತ ಹಂತದ ಸೂಚನೆಗಳು" else "Step-by-Step Instructions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) { page ->
                        Card(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (isKannada)
                                        "ಹಂತ ${page + 1} / ${steps.size}"
                                    else
                                        "Step ${page + 1} / ${steps.size}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB71C1C)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = steps[page],
                                    fontSize = 18.sp,
                                    lineHeight = 24.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Next / Previous Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            enabled = pagerState.currentPage > 0
                        ) {
                            Text(if (isKannada) "ಹಿಂದೆ" else "Previous")
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            enabled = pagerState.currentPage < steps.size - 1
                        ) {
                            Text(if (isKannada) "ಮುಂದೆ" else "Next")
                        }
                    }
                }
            }

            // TTS Button
            item {
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { isTtsOn = !isTtsOn },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTtsOn) Color(0xFFB71C1C) else Color(0xFFFDECEA),
                        contentColor = if (isTtsOn) Color.White else Color(0xFFB71C1C)
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isKannada) "ಆಡಿಯೋ ಮೋಡ್ (TTS)" else "Audio Mode (TTS)")
                }

                // Warning + Install Kannada Voice Button
                if (isKannada && isTtsOn && !ttsKannadaSupported) {

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Kannada voice not installed. Please install Kannada voice in Google Text-to-Speech settings.",
                        color = Color.Red,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            val intent = Intent("com.android.settings.TTS_SETTINGS")
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Install Kannada Voice")
                    }
                }
            }

            // Do's and Don'ts
            item {
                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        text = if (isKannada) "ಮಾಡಬೇಕಾದ ಮತ್ತು ಮಾಡಬಾರದ ಕೆಲಸಗಳು" else "Do's and Don'ts",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isKannada) "ಮಾಡಿ (Do's)" else "Do's",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            dos.forEach {
                                Text("• $it", modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEA))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isKannada) "ಬೇಡ (Don'ts)" else "Don'ts",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB71C1C)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            donts.forEach {
                                Text("• $it", modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Column(modifier = Modifier.padding(16.dp)) {

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = Uri.parse("tel:108")
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isKannada) "ತುರ್ತು ಕರೆ (108)" else "Call Emergency (108)")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            val shareText = buildString {
                                append(if (isKannada) emergency.titleKn else emergency.titleEn)
                                append("\n\n")
                                steps.forEachIndexed { index, step ->
                                    append("Step ${index + 1}: $step\n")
                                }
                            }

                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share via"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isKannada) "ಹಂಚಿಕೊಳ್ಳಿ" else "Share")
                    }
                }
            }
        }
    }
}
