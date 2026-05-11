package com.stephen.nafsicare.ui.screens.progress

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.stephen.nafsicare.ui.theme.*

@Composable
fun ProgressScreen(navController: NavController) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    val auth = if (!isInPreview) remember { FirebaseAuth.getInstance() } else null
    val db = if (!isInPreview) remember { FirebaseFirestore.getInstance() } else null
    
    var logs by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    var loading by remember { mutableStateOf(!isInPreview) }

    LaunchedEffect(Unit) {
        if (isInPreview) {
            logs = listOf(
                mapOf("steps" to 12400L, "sleep" to 8.2, "water" to 9L, "timestamp" to System.currentTimeMillis()),
                mapOf("steps" to 8500L, "sleep" to 7.0, "water" to 6L, "timestamp" to System.currentTimeMillis() - 86400000)
            )
            return@LaunchedEffect
        }
        val userId = auth?.currentUser?.uid ?: return@LaunchedEffect
        db?.collection("checkins")?.document(userId)?.collection("daily")
            ?.orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            ?.limit(7)?.get()?.addOnSuccessListener { docs ->
                logs = docs.documents.map { it.data ?: emptyMap() }
                loading = false
            }?.addOnFailureListener { loading = false }
    }

    ProgressContent(
        navController = navController,
        logs = logs,
        loading = loading,
        onShare = {
            if (logs.isNotEmpty()) {
                val latest = logs.first()
                val shareText = "My NafsiCare Weekly Stats 📊\nSteps: ${latest["steps"]}\nSleep: ${latest["sleep"]}h\nWater: ${latest["water"]} glasses\nFeeling healthy! 🌱"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(intent, "Share Progress"))
            }
        }
    )
}

@Composable
fun ProgressContent(navController: NavController, logs: List<Map<String, Any>>, loading: Boolean, onShare: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Scaffold(containerColor = NavyDark) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp)) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Weekly Trends 📊", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Analysis of last 7 days", color = TextMuted, fontSize = 14.sp)
                    }
                    IconButton(onClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onShare() }, modifier = Modifier.background(NavyMedium, CircleShape)) {
                        Icon(Icons.Default.Share, null, tint = MintGreen, modifier = Modifier.size(20.dp))
                    }
                }
            }
            if (loading) {
                item { Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = MintGreen) } }
            } else if (logs.isEmpty()) {
                item { Text("Start tracking to see your weekly health insights!", color = TextMuted, modifier = Modifier.fillMaxWidth().padding(top = 40.dp)) }
            } else {
                val avgSteps = logs.map { (it["steps"] as? Number)?.toInt() ?: 0 }.average().toInt()
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium), shape = RoundedCornerShape(20.dp)) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Step Trends", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Avg: $avgSteps", color = MintGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Row(modifier = Modifier.fillMaxWidth().height(100.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                                logs.reversed().forEach { data ->
                                    val steps = (data["steps"] as? Number)?.toInt() ?: 0
                                    val barHeight = (steps.toFloat() / 15000f).coerceIn(0.1f, 1f) * 80
                                    Box(modifier = Modifier.width(24.dp).height(barHeight.dp).background(Brush.verticalGradient(listOf(MintGreen, ElectricBlue)), RoundedCornerShape(6.dp)))
                                }
                            }
                        }
                    }
                }
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium.copy(0.5f)), shape = RoundedCornerShape(20.dp)) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            StatMini("💧 Water", "${logs.count { ((it["water"] as? Number)?.toLong() ?: 0L) >= 8L }}/7", ElectricBlue)
                            StatMini("🌙 Sleep", "${logs.count { ((it["sleep"] as? Number)?.toDouble() ?: 0.0) >= 7.0 }}/7", MintGreen)
                        }
                    }
                }
                item {
                    Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = NavyMedium), shape = RoundedCornerShape(16.dp)) {
                        Text("Return to Dashboard", color = Color.White)
                    }
                }
                item { Text("Sync History", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                items(logs) { HistoryItem(it) }
            }
        }
    }
}

@Composable
fun StatMini(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
fun HistoryItem(data: Map<String, Any>) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium.copy(0.6f)), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(NavyDark, CircleShape), contentAlignment = Alignment.Center) { Text("📉") }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                val s = (data["steps"] as? Number)?.toInt() ?: 0
                val h = (data["sleep"] as? Number)?.toDouble() ?: 0.0
                Text("$s steps • ${"%.1f".format(h)}h sleep", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Vitals synchronized", color = TextMuted, fontSize = 12.sp)
            }
            Text("${(data["water"] as? Number)?.toInt() ?: 0} 💧", color = ElectricBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun ProgressScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            ProgressContent(rememberNavController(), emptyList(), false, {})
        }
    }
}
