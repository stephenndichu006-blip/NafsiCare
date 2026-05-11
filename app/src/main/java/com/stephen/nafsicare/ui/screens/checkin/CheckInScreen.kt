package com.stephen.nafsicare.ui.screens.checkin

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.stephen.nafsicare.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CheckInScreen(navController: NavController) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    val haptic = LocalHapticFeedback.current
    
    val auth = if (!isInPreview) remember { FirebaseAuth.getInstance() } else null
    val db = if (!isInPreview) remember { FirebaseFirestore.getInstance() } else null
    val prefs = remember { context.getSharedPreferences("NafsiCarePrefs", android.content.Context.MODE_PRIVATE) }
    
    var autoSleepHours by remember { mutableFloatStateOf(0f) }
    var autoSteps by remember { mutableIntStateOf(0) }
    var waterCount by remember { mutableIntStateOf(0) }
    var lastUpdate by remember { mutableStateOf("Not synced") }
    var showGoalCelebration by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(!isInPreview) }
    var isSyncing by remember { mutableStateOf(false) }

    val uid = auth?.currentUser?.uid

    // CRASH-PROOF: Dispose listener on exit
    DisposableEffect(uid) {
        var listener: ListenerRegistration? = null
        if (!isInPreview && uid != null && db != null) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            listener = db.collection("checkins").document(uid).collection("daily").document(today)
                .addSnapshotListener { doc, _ ->
                    if (doc != null && doc.exists()) {
                        waterCount = doc.getLong("water")?.toInt() ?: 0
                        autoSleepHours = doc.getDouble("sleep")?.toFloat() ?: 0f
                        autoSteps = doc.getLong("steps")?.toInt() ?: 0
                        val ts = doc.getLong("timestamp") ?: System.currentTimeMillis()
                        lastUpdate = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
                    }
                    isLoading = false
                }
        } else { isLoading = false }
        onDispose { listener?.remove() }
    }

    if (showGoalCelebration) {
        AlertDialog(
            onDismissRequest = { showGoalCelebration = false },
            containerColor = NavyMedium,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Goal Reached! 💧", color = MintGreen, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            text = { Text("Fantastic! You've reached your daily hydration goal. Your body is performing at 100% efficiency! ✨", color = Color.White, textAlign = TextAlign.Center) },
            confirmButton = {
                Button(onClick = { showGoalCelebration = false }, colors = ButtonDefaults.buttonColors(containerColor = MintGreen), modifier = Modifier.fillMaxWidth()) {
                    Text("Brilliant!", color = NavyDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    CheckInContent(
        isLoading = isLoading,
        isSyncing = isSyncing,
        autoSleepHours = autoSleepHours,
        autoSteps = autoSteps,
        waterCount = waterCount,
        lastUpdate = lastUpdate,
        onWaterChange = { delta ->
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val newCount = (waterCount + delta).coerceAtLeast(0)
            if (newCount == 8 && waterCount < 8) showGoalCelebration = true
            waterCount = newCount
        },
        onSleepChange = { delta ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            autoSleepHours = (autoSleepHours + delta).coerceIn(0f, 24f)
        },
        onSyncNow = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (uid != null && db != null) {
                isSyncing = true
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val actualSteps = prefs.getInt("steps_actual_total", autoSteps)
                val realData = mapOf("steps" to actualSteps, "sleep" to autoSleepHours, "water" to waterCount, "timestamp" to System.currentTimeMillis(), "syncType" to "UserVerified")
                
                db.collection("checkins").document(uid).collection("daily").document(today)
                    .set(realData, com.google.firebase.firestore.SetOptions.merge())
                    .addOnSuccessListener { 
                        isSyncing = false 
                        Toast.makeText(context, "Health Vitals Synchronized! ☁️", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { isSyncing = false }
            }
        },
        onBack = { navController.popBackStack() }
    )
}

@Composable
fun CheckInContent(
    isLoading: Boolean, isSyncing: Boolean, autoSleepHours: Float, autoSteps: Int, waterCount: Int, lastUpdate: String,
    onWaterChange: (Int) -> Unit, onSleepChange: (Float) -> Unit, onSyncNow: () -> Unit, onBack: () -> Unit
) {
    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(NavyDark), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = MintGreen) }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(NavyDark).verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Health Intel ✅", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Last Verified Sync: $lastUpdate", color = TextMuted, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(24.dp))

        MetricInputCard("🚶", "Verified steps", "$autoSteps", MintGreen, {}, {}, false)
        Spacer(modifier = Modifier.height(12.dp))
        MetricInputCard("🌙", "Sleep recovery", "${"%.1f".format(autoSleepHours)}h", ElectricBlue, { onSleepChange(0.5f) }, { onSleepChange(-0.5f) })
        Spacer(modifier = Modifier.height(12.dp))
        MetricInputCard("💧", "Hydration log", "$waterCount/8", Color.Cyan, { onWaterChange(1) }, { onWaterChange(-1) })

        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onSyncNow, modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = MintGreen), shape = RoundedCornerShape(16.dp), enabled = !isSyncing) {
            if (isSyncing) CircularProgressIndicator(color = NavyDark, modifier = Modifier.size(24.dp))
            else Text("Sync Vitals to Cloud ☁️", color = NavyDark, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))) {
            Text("Return to Dashboard", color = Color.White)
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun MetricInputCard(icon: String, title: String, value: String, color: Color, onPlus: () -> Unit, onMinus: () -> Unit, showControls: Boolean = true) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium), shape = RoundedCornerShape(20.dp)) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(color.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) { Text(icon, fontSize = 20.sp) }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(title, color = color, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (showControls) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onMinus, modifier = Modifier.size(32.dp).background(NavyDark, CircleShape)) { Text("-", color = Color.White, fontWeight = FontWeight.Bold) }
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(onClick = onPlus, modifier = Modifier.size(32.dp).background(color.copy(0.2f), CircleShape)) { Text("+", color = color, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
