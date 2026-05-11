package com.stephen.nafsicare.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.stephen.nafsicare.R
import com.stephen.nafsicare.data.AuthViewModel
import com.stephen.nafsicare.navigation.REGISTER
import com.stephen.nafsicare.ui.theme.*

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    val authViewModel = if (!isInPreview) remember { AuthViewModel(navController, context) } else null

    LoginContent(
        onLogin = { email, password, onResult -> 
            authViewModel?.login(email, password) { success ->
                onResult(success)
            }
        },
        onNavigateToRegister = { navController.navigate(REGISTER) },
        onForgotPassword = { email -> authViewModel?.forgotPassword(email) }
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LoginContent(
    onLogin: (String, String, (Boolean) -> Unit) -> Unit,
    onNavigateToRegister: () -> Unit,
    onForgotPassword: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    
    var failedAttempts by rememberSaveable { mutableStateOf(0) }
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    
    // Autofill Setup
    val autofill = LocalAutofill.current
    val autofillTree = LocalAutofillTree.current

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = NavyMedium,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Reset Password", color = MintGreen, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter your email for a password reset link.", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        placeholder = { Text("email@example.com", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintGreen,
                            unfocusedBorderColor = NavyDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = NavyDark,
                            unfocusedContainerColor = NavyDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (resetEmail.isNotBlank()) {
                            onForgotPassword(resetEmail)
                            showResetDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Send Reset Link", color = NavyDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyDark)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(Brush.verticalGradient(listOf(MintGreen.copy(alpha = 0.15f), Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Welcome Back 👋", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text("Sign in to your soul health journey", color = Color.White.copy(0.6f), fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp, bottom = 32.dp))

            // Email Field with Professional Autofill
            val emailNode = remember { AutofillNode(autofillTypes = listOf(AutofillType.EmailAddress), onFill = { email = it }) }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address", color = TextMuted) },
                leadingIcon = { Text("✉️", fontSize = 18.sp) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false
                ),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { emailNode.boundingBox = it.localBoundingBoxOf(it.parentLayoutCoordinates!!) }
                    .onFocusChanged { if (it.isFocused) autofill?.requestAutofillForNode(emailNode) else autofill?.cancelAutofillForNode(emailNode) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintGreen,
                    unfocusedBorderColor = NavyMedium,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = NavyMedium.copy(alpha = 0.7f),
                    unfocusedContainerColor = NavyMedium.copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field with Professional Autofill
            val passNode = remember { AutofillNode(autofillTypes = listOf(AutofillType.Password), onFill = { password = it }) }
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", color = TextMuted) },
                leadingIcon = { Text("🔒", fontSize = 18.sp) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text(if (passwordVisible) "Hide" else "Show", color = MintGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { passNode.boundingBox = it.localBoundingBoxOf(it.parentLayoutCoordinates!!) }
                    .onFocusChanged { if (it.isFocused) autofill?.requestAutofillForNode(passNode) else autofill?.cancelAutofillForNode(passNode) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintGreen,
                    unfocusedBorderColor = NavyMedium,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = NavyMedium.copy(alpha = 0.7f),
                    unfocusedContainerColor = NavyMedium.copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth().height(40.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                this@Column.AnimatedVisibility(
                    visible = failedAttempts >= 2,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Text(
                        "Forgot Password?",
                        color = MintGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp).clickable { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            resetEmail = email 
                            showResetDialog = true
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { 
                    if (!isLoading) {
                        isLoading = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLogin(email, password) { success ->
                            isLoading = false
                            if (success) failedAttempts = 0 else failedAttempts++
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                shape = RoundedCornerShape(18.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = NavyDark, strokeWidth = 2.dp)
                } else {
                    Text("Login Account →", color = NavyDark, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ", color = TextMuted, fontSize = 14.sp)
                Text(
                    "Register",
                    color = MintGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onNavigateToRegister() 
                    }
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            LoginContent(onLogin = { _, _, _ -> }, onNavigateToRegister = {}, onForgotPassword = {})
        }
    }
}
