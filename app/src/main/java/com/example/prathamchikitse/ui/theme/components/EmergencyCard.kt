package com.example.prathamchikitse.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prathamchikitse.R
import com.example.prathamchikitse.model.EmergencyModel

@Composable
fun EmergencyCard(
    emergency: EmergencyModel,
    isKannada: Boolean,
    onClick: () -> Unit
) {

    // Map emergency id to drawable image
    val imageRes = when (emergency.id) {
        "1" -> R.drawable.snake_bite
        "2" -> R.drawable.heart_attack
        "5" -> R.drawable.fracture
        "6" -> R.drawable.electric_shock
        "7" -> R.drawable.cpr
        "10" -> R.drawable.bleeding
        "11" -> R.drawable.diabetes
        "12" -> R.drawable.fainting
        "13" -> R.drawable.stroke
        "14" -> R.drawable.gastric_pain

        else -> R.drawable.ic_launcher_foreground
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Image box (same style as before)
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFDECEA)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = emergency.titleEn,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = if (isKannada) emergency.titleKn else emergency.titleEn,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = if (isKannada) "ತುರ್ತು ಸಹಾಯ ಪಡೆಯಿರಿ" else "Get emergency help now",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}