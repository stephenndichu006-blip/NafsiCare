package com.stephen.nafsicare.ui.screens.Medication

import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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

/**
 * Advanced Medication Data Model with Inventory Management.
 */
data class Medication(
    val id: String = "",
    val name: String = "",
    val dosage: String = "",
    val time: String = "",
    val taken: Boolean = false,
    val lastUpdated: String = "",
    val stockCount: Int = 0,
    val initialStock: Int = 0
)

@Composable
fun MedicationScreen(navController: NavController) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    val haptic = LocalHapticFeedback.current

    val auth = if (!isInPreview) remember { FirebaseAuth.getInstance() } else null
    val db = if (!isInPreview) remember { FirebaseFirestore.getInstance() } else null
    val uid = auth?.currentUser?.uid

    var medsList by remember { mutableStateOf(listOf<Medication>()) }
    var isFetching by remember { mutableStateOf(!isInPreview) }
    
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    DisposableEffect(uid) {
        var listener: ListenerRegistration? = null
        if (!isInPreview && uid != null && db != null) {
            listener = db.collection("medications").document(uid).collection("list")
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        medsList = snapshot.documents.map { doc ->
                            val medTaken = doc.getBoolean("taken") ?: false
                            val lastDate = doc.getString("lastUpdated") ?: ""
                            val actualTaken = if (lastDate == today) medTaken else false
                            Medication(
                                id = doc.id,
                                name = doc.getString("name") ?: "",
                                dosage = doc.getString("dosage") ?: "",
                                time = doc.getString("time") ?: "",
                                taken = actualTaken,
                                lastUpdated = lastDate,
                                stockCount = doc.getLong("stockCount")?.toInt() ?: 0,
                                initialStock = doc.getLong("initialStock")?.toInt() ?: 0
                            )
                        }.sortedBy { it.time }
                    }
                    isFetching = false
                }
        } else if (isInPreview) {
            medsList = listOf(Medication("1", "Vitamins", "1 cap", "08:00 AM", false, "", 4, 30))
            isFetching = false
        } else { isFetching = false }
        onDispose { listener?.remove() }
    }

    MedicationContent(
        navController = navController,
        medsList = medsList,
        isFetching = isFetching,
        onAddMed = { name, dose, time, stock ->
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (uid != null && db != null) {
                val newMed = mapOf("name" to name, "dosage" to dose, "time" to time, "taken" to false, "lastUpdated" to today, "stockCount" to stock, "initialStock" to stock)
                db.collection("medications").document(uid).collection("list").add(newMed)
                    .addOnSuccessListener { Toast.makeText(context, "Inventory Initialized!", Toast.LENGTH_SHORT).show() }
            }
        },
        onDeleteMed = { id ->
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (uid != null && db != null) db.collection("medications").document(uid).collection("list").document(id).delete()
        },
        onToggleTaken = { med ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (uid != null && db != null) {
                val newTaken = !med.taken
                val newStock = if (newTaken) (med.stockCount - 1).coerceAtLeast(0) else (med.stockCount + 1).coerceAtMost(med.initialStock)
                db.collection("medications").document(uid).collection("list").document(med.id)
                    .update(mapOf("taken" to newTaken, "lastUpdated" to today, "stockCount" to newStock))
            }
        },
        onRefill = { med ->
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (uid != null && db != null) {
                db.collection("medications").document(uid).collection("list").document(med.id).update("stockCount", med.initialStock)
                Toast.makeText(context, "Supply Refilled! 💊", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

@Composable
fun MedicationContent(
    navController: NavController,
    medsList: List<Medication>,
    isFetching: Boolean,
    onAddMed: (String, String, String, Int) -> Unit,
    onDeleteMed: (String) -> Unit,
    onToggleTaken: (Medication) -> Unit,
    onRefill: (Medication) -> Unit
) {
    var openAddDialog by remember { mutableStateOf(false) }
    var showAchievement by remember { mutableStateOf(false) }
    var medToDelete by remember { mutableStateOf<Medication?>(null) }
    
    val progress = if (medsList.isNotEmpty()) medsList.count { it.taken }.toFloat() / medsList.size.toFloat() else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "medProgress")

    LaunchedEffect(progress) { if (progress == 1f && medsList.isNotEmpty()) showAchievement = true }

    Scaffold(
        containerColor = NavyDark,
        floatingActionButton = {
            FloatingActionButton(onClick = { openAddDialog = true }, containerColor = MintGreen, shape = RoundedCornerShape(16.dp)) {
                Text("+", color = NavyDark, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Medication Hub 💊", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Inventory & Supply Tracking", color = TextMuted, fontSize = 12.sp)
                }
            }

            if (medsList.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), colors = CardDefaults.cardColors(NavyMedium), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Doses Completed", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${(progress * 100).toInt()}%", color = MintGreen, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = MintGreen, trackColor = NavyDark)
                    }
                }
            }

            if (isFetching) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = MintGreen) }
            } else if (medsList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Supply hub empty. Add medications!", color = TextMuted) }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                    items(medsList) { med -> MedCard(med, { onToggleTaken(med) }, { medToDelete = med }, { onRefill(med) }) }
                }
            }
        }

        if (openAddDialog) AddMedDialog(onDismiss = { openAddDialog = false }, onAdd = { n, d, t, s -> onAddMed(n, d, t, s); openAddDialog = false })
        
        if (showAchievement) {
            AlertDialog(
                onDismissRequest = { showAchievement = false }, containerColor = NavyMedium, shape = RoundedCornerShape(28.dp),
                title = { Text("Winning Streak! ✨", color = MintGreen, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                text = { Text("All medications taken for today. Supply levels updated! 🌱", color = Color.White, textAlign = TextAlign.Center) },
                confirmButton = { Button(onClick = { showAchievement = false }, colors = ButtonDefaults.buttonColors(containerColor = MintGreen), modifier = Modifier.fillMaxWidth()) { Text("Wonderful!", color = NavyDark, fontWeight = FontWeight.Bold) } }
            )
        }

        if (medToDelete != null) {
            AlertDialog(
                onDismissRequest = { medToDelete = null }, containerColor = NavyMedium, shape = RoundedCornerShape(28.dp),
                title = { Text("Confirm Removal", color = Color.White, fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to remove ${medToDelete?.name} from your inventory hub?", color = TextMuted) },
                confirmButton = { Button(onClick = { onDeleteMed(medToDelete!!.id); medToDelete = null }, colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)) { Text("Delete", color = Color.White) } },
                dismissButton = { TextButton(onClick = { medToDelete = null }) { Text("Cancel", color = Color.White) } }
            )
        }
    }
}

@Composable
fun MedCard(med: Medication, onToggle: () -> Unit, onDelete: () -> Unit, onRefill: () -> Unit) {
    val isLowStock = med.stockCount <= 5
    val inventoryProgress = if (med.initialStock > 0) med.stockCount.toFloat() / med.initialStock.toFloat() else 0f
    Card(colors = CardDefaults.cardColors(containerColor = if (med.taken) NavyMedium.copy(0.6f) else NavyMedium), shape = RoundedCornerShape(20.dp), modifier = Modifier.animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(44.dp).background(if (med.taken) NavyDark else MintGreen.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) { Text(if (med.taken) "✅" else "💊") }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(med.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge.copy(textDecoration = if (med.taken) TextDecoration.LineThrough else null))
                        Text(med.dosage, color = TextMuted, fontSize = 13.sp)
                        Text(med.time, color = if (med.taken) TextMuted else MintGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Checkbox(checked = med.taken, onCheckedChange = { onToggle() }, colors = CheckboxDefaults.colors(checkedColor = MintGreen, uncheckedColor = TextMuted))
            }
            Spacer(modifier = Modifier.height(12.dp)); HorizontalDivider(color = Color.White.copy(0.05f)); Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Supply: ${med.stockCount} left", color = if (isLowStock) Color.Yellow else TextMuted, fontSize = 11.sp)
                    if (isLowStock) { Spacer(modifier = Modifier.width(4.dp)); Icon(Icons.Default.Warning, "Low Stock", tint = Color.Yellow, modifier = Modifier.size(12.dp)) }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(progress = { inventoryProgress }, modifier = Modifier.width(60.dp).height(4.dp).clip(CircleShape), color = if (isLowStock) Color.Yellow else MintGreen, trackColor = NavyDark)
                    IconButton(onClick = onRefill, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Refresh, "Refill", tint = MintGreen, modifier = Modifier.size(16.dp)) }
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Delete, "Delete", tint = Color.Red.copy(0.6f), modifier = Modifier.size(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun AddMedDialog(onDismiss: () -> Unit, onAdd: (String, String, String, Int) -> Unit) {
    var n by remember { mutableStateOf("") }; var d by remember { mutableStateOf("") }; var t by remember { mutableStateOf("") }; var s by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = NavyMedium, shape = RoundedCornerShape(24.dp),
        title = { Text("New Supply Hub Entry", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = n, onValueChange = { n = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = MintGreen, focusedLabelColor = MintGreen, unfocusedLabelColor = TextMuted))
                OutlinedTextField(value = d, onValueChange = { d = it }, label = { Text("Dosage (e.g. 1 pill)") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = MintGreen, focusedLabelColor = MintGreen, unfocusedLabelColor = TextMuted))
                OutlinedTextField(value = t, onValueChange = { t = it }, label = { Text("Time (e.g. 08:00 AM)") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = MintGreen, focusedLabelColor = MintGreen, unfocusedLabelColor = TextMuted))
                OutlinedTextField(value = s, onValueChange = { s = it }, label = { Text("Initial Stock (Total pills)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = MintGreen, focusedLabelColor = MintGreen, unfocusedLabelColor = TextMuted))
            }
        },
        confirmButton = { Button(onClick = { if (n.isNotBlank()) onAdd(n, d, t, s.toIntOrNull() ?: 30) }, colors = ButtonDefaults.buttonColors(containerColor = MintGreen)) { Text("Save to Hub", color = NavyDark) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}

@Preview(showSystemUi = true)
@Composable
fun MedicationScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            MedicationContent(rememberNavController(), listOf(Medication("1", "Vitamins", "1 cap", "08:00 AM", false, "", 4, 30)), false, {_,_,_,_ ->}, {}, {}, {})
        }
    }
}
