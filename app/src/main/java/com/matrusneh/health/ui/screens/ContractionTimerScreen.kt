package com.matrusneh.health.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

data class ContractionLog(
    val startTime: Long,
    val durationSeconds: Int,
    val gapSeconds: Int // time since last contraction
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractionTimerScreen(navController: NavController) {
    var isTracking by remember { mutableStateOf(false) }
    var currentStartTime by remember { mutableStateOf(0L) }
    var currentDuration by remember { mutableStateOf(0) }
    var logs by remember { mutableStateOf(listOf<ContractionLog>()) }

    // Timer effect
    LaunchedEffect(isTracking) {
        while (isTracking) {
            delay(1000)
            currentDuration++
        }
    }

    Scaffold(
        topBar = { SimpleTopAppBar("Contraction Timer", onBack = { navController.popBackStack() }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Track Contractions / ನೋವು ಟೈಮರ್", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(32.dp))

            // Big Timer Button
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(if (isTracking) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary)
                    .clickable {
                        if (!isTracking) {
                            // Start
                            currentStartTime = System.currentTimeMillis()
                            currentDuration = 0
                            isTracking = true
                        } else {
                            // Stop
                            val gap = if (logs.isNotEmpty()) {
                                ((currentStartTime - logs.first().startTime) / 1000).toInt()
                            } else {
                                0
                            }
                            val newLog = ContractionLog(currentStartTime, currentDuration, gap)
                            logs = listOf(newLog) + logs
                            isTracking = false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isTracking) "STOP" else "START",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isTracking) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatTime(currentDuration),
                            color = Color.White,
                            fontSize = 24.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            Text("Recent History", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))

            if (logs.isEmpty()) {
                Text("No contractions recorded yet.", color = Color.Gray, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(logs) { log ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Duration: ${formatTime(log.durationSeconds)}", fontWeight = FontWeight.Bold)
                                    val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(log.startTime))
                                    Text("Started: $timeStr", fontSize = 12.sp, color = Color.Gray)
                                }
                                if (log.gapSeconds > 0) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Gap", color = Color.Gray, fontSize = 12.sp)
                                        Text(formatTime(log.gapSeconds), fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
