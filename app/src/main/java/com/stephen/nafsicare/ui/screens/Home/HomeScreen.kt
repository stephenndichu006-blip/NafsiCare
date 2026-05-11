package com.stephen.nafsicare.ui.screens.Home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.google.firebase.firestore.ListenerRegistration
import com.stephen.nafsicare.navigation.*
import com.stephen.nafsicare.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    
    var userName by remember { mutableStateOf("User") }
    var wellnessScore by remember { mutableIntStateOf(0) }
    var waterCount by remember { mutableIntStateOf(0) }
    var sleepHours by remember { mutableFloatStateOf(0f) }
    var stepCount by remember { mutableIntStateOf(0) }
    
    var isLoading by remember { mutableStateOf(!isInPreview) }

    // CRASH-PROOF: Proper cleanup of multiple listeners
    DisposableEffect(Unit) {
        var userListener: ListenerRegistration? = null
        var checkinListener: ListenerRegistration? = null

        if (!isInPreview) {
            val auth = FirebaseAuth.getInstance()
            val db = FirebaseFirestore.getInstance()
            val uid = auth.currentUser?.uid
            
            if (uid != null) {
                userListener = db.collection("users").document(uid).addSnapshotListener { doc, _ ->
                    if (doc != null && doc.exists()) {
                        userName = doc.getString("fullName")?.split(" ")?.first() ?: "User"
                    }
                }

                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                checkinListener = db.collection("checkins").document(uid).collection("daily").document(today)
                    .addSnapshotListener { doc, _ ->
                        if (doc != null && doc.exists()) {
                            waterCount = (doc.getLong("water") ?: 0).toInt()
                            sleepHours = (doc.getDouble("sleep") ?: 0.0).toFloat()
                            stepCount = (doc.getLong("steps") ?: 0).toInt()
                            
                            val waterProg = (minOf(waterCount, 8) / 8f) * 33.3f
                            val sleepProg = (minOf(sleepHours, 8f) / 8f) * 33.3f
                            val stepProg = (minOf(stepCount, 10000) / 10000f) * 33.4f
                            wellnessScore = (waterProg + sleepProg + stepProg).toInt().coerceIn(0, 100)
                        }
                        isLoading = false
                    }
            } else {
                isLoading = false
            }
        }

        onDispose {
            userListener?.remove()
            checkinListener?.remove()
        }
    }

    HomeContent(
        navController = navController,
        userName = userName,
        wellnessScore = wellnessScore,
        stepCount = stepCount,
        waterCount = waterCount,
        sleepHours = sleepHours,
        isLoading = isLoading
    )
}

@Composable
fun HomeContent(
    navController: NavController,
    userName: String,
    wellnessScore: Int,
    stepCount: Int,
    waterCount: Int,
    sleepHours: Float,
    isLoading: Boolean
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val numberFormat = NumberFormat.getInstance(Locale.getDefault())

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(NavyDark), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MintGreen)
        }
        return
    }

    Scaffold(
        containerColor = NavyDark,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val intent = Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:1199") }
                    context.startActivity(intent)
                },
                containerColor = ErrorRed,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) { Text("SOS", fontWeight = FontWeight.Bold) }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("NAFSICARE", color = MintGreen, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("Hello, $userName 👋", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(NavyMedium).clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        navController.navigate(PROFILE) 
                    },
                    contentAlignment = Alignment.Center
                ) { Text(userName.take(1), color = MintGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium), shape = RoundedCornerShape(28.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Wellness Index", color = TextMuted, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                        Canvas(modifier = Modifier.size(120.dp)) {
                            drawArc(color = NavyDark, startAngle = 135f, sweepAngle = 270f, useCenter = false, style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round))
                            drawArc(brush = Brush.linearGradient(listOf(MintGreen, ElectricBlue)), startAngle = 135f, sweepAngle = 270f * (wellnessScore / 100f), useCenter = false, style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round))
                        }
                        Text("$wellnessScore", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("🏃 Verified Steps", color = MintGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(numberFormat.format(stepCount), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("100% Actual human movement", color = TextMuted, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActivityBox("💧 Water", "$waterCount/8L", waterCount/8f, ElectricBlue, Modifier.weight(1f))
                ActivityBox("🌙 Sleep", "${"%.1f".format(sleepHours)}h/8h", sleepHours/8f, MintGreen, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val actions = listOf(
                    Triple("✅", "Sync", CHECKIN), 
                    Triple("💊", "Meds", MEDICATION), 
                    Triple("💡", "Tips", TIPS), 
                    Triple("📊", "Stats", PROGRESS)
                )
                actions.forEach { (icon, label, route) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NavyMedium)
                            .clickable { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                navController.navigate(route) 
                            }
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(icon, fontSize = 22.sp)
                        Text(label, color = Color.White, fontSize = 11.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ActivityBox(title: String, value: String, progress: Float, color: Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = NavyMedium), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = color,
                trackColor = NavyDark
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            HomeContent(
                navController = rememberNavController(),
                userName = "User",
                wellnessScore = 85,
                stepCount = 10000,
                waterCount = 8,
                sleepHours = 8.0f,
                isLoading = false
            )
        }
    }
}
