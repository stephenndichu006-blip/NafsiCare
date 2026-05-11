package com.stephen.nafsicare.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.stephen.nafsicare.R
import com.stephen.nafsicare.data.AuthViewModel
import com.stephen.nafsicare.ui.theme.*

@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    val haptic = LocalHapticFeedback.current

    val authViewModel = if (!isInPreview) remember { AuthViewModel(navController, context) } else null
    val auth = if (!isInPreview) remember { FirebaseAuth.getInstance() } else null
    val db = if (!isInPreview) remember { FirebaseFirestore.getInstance() } else null

    var fullName by remember { mutableStateOf(if (isInPreview) "Stephen Maina" else "Loading...") }
    var email by remember { mutableStateOf(if (isInPreview) "stephen@example.com" else (auth?.currentUser?.email ?: "No Email")) }
    var nameInput by remember { mutableStateOf("") }
    
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (isInPreview) return@LaunchedEffect
        val uid = auth?.currentUser?.uid ?: return@LaunchedEffect
        db?.collection("users")?.document(uid)?.get()?.addOnSuccessListener { doc ->
            if (doc.exists()) {
                val name = doc.getString("fullName") ?: "User"
                fullName = name
                nameInput = name
            }
        }
    }

    ProfileContent(
        fullName = fullName,
        email = email,
        nameInput = nameInput,
        isSaving = isSaving,
        onNameChange = { nameInput = it },
        onSaveProfile = {
            if (nameInput.isBlank()) {
                Toast.makeText(context, "Name cannot be empty", Toast.LENGTH_SHORT).show()
                return@ProfileContent
            }
            
            isSaving = true
            val uid = auth?.currentUser?.uid ?: return@ProfileContent

            db?.collection("users")?.document(uid)?.update("fullName", nameInput.trim())
                ?.addOnSuccessListener {
                    fullName = nameInput
                    isSaving = false
                    Toast.makeText(context, "Profile Data Synced! ✨", Toast.LENGTH_SHORT).show()
                }
                ?.addOnFailureListener {
                    isSaving = false
                    Toast.makeText(context, "Sync Failed. Check network.", Toast.LENGTH_SHORT).show()
                }
        },
        onLogout = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (!isInPreview) {
                authViewModel?.logout()
                Toast.makeText(context, "Sign out successful", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

@Composable
fun ProfileContent(
    fullName: String, email: String, nameInput: String,
    isSaving: Boolean, onNameChange: (String) -> Unit,
    onSaveProfile: () -> Unit, onLogout: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(NavyDark).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(NavyMedium), contentAlignment = Alignment.Center) {
            Image(painter = painterResource(id = R.drawable.logo), contentDescription = null, modifier = Modifier.size(60.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(fullName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(email, color = TextMuted, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(32.dp))

        // EDITABLE IDENTITY CARD
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium), shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Account Identity", color = MintGreen, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = nameInput, onValueChange = onNameChange,
                    label = { Text("Update Display Name", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = MintGreen),
                    singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Button(
                    onClick = onSaveProfile,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSaving
                ) {
                    if (isSaving) CircularProgressIndicator(color = NavyDark, modifier = Modifier.size(20.dp))
                    else Text("Update Profile", color = NavyDark, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyMedium), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileItem("Cloud Server", "Active ☁️")
                HorizontalDivider(color = NavyDark, modifier = Modifier.padding(vertical = 8.dp))
                ProfileItem("App Version", "v1.0.0 (Release)")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = ErrorRed), shape = RoundedCornerShape(16.dp)) {
            Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted, fontSize = 14.sp)
        Text(value, color = MintGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            ProfileContent("Stephen Maina", "stephen@example.com", "Stephen", false, {}, {}, {})
        }
    }
}
