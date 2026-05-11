package com.stephen.nafsicare.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.stephen.nafsicare.R
import com.stephen.nafsicare.navigation.HOME
import com.stephen.nafsicare.navigation.ONBOARDING
import com.stephen.nafsicare.navigation.SPLASH
import com.stephen.nafsicare.ui.theme.*
import kotlinx.coroutines.delay

/**
 * SplashScreen provides a smooth entry into the NafsiCare experience.
 * Uses subtle animations and professional branding.
 */
@Composable
fun SplashScreen(navController: NavController) {
    val isInPreview = LocalInspectionMode.current
    val auth = if (!isInPreview) remember { FirebaseAuth.getInstance() } else null

    var logoVisible by remember { mutableStateOf(false) }
    var textVisible by remember { mutableStateOf(false) }
    var taglineVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (isInPreview) return@LaunchedEffect
        
        delay(300); logoVisible = true
        delay(600); textVisible = true
        delay(400); taglineVisible = true
        delay(1800)
        
        if (auth?.currentUser != null) {
            navController.navigate(HOME) { popUpTo(SPLASH) { inclusive = true } }
        } else {
            navController.navigate(ONBOARDING) { popUpTo(SPLASH) { inclusive = true } }
        }
    }

    SplashContent(
        logoVisible = logoVisible,
        textVisible = textVisible,
        taglineVisible = taglineVisible
    )
}

@Composable
fun SplashContent(
    logoVisible: Boolean,
    textVisible: Boolean,
    taglineVisible: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ), label = "ringScale"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ), label = "ringAlpha"
    )

    val logoScale by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "logoScale"
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (textVisible) 1f else 0f,
        animationSpec = tween(800), label = "textAlpha"
    )
    val taglineAlpha by animateFloatAsState(
        targetValue = if (taglineVisible) 1f else 0f,
        animationSpec = tween(800), label = "taglineAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark),
        contentAlignment = Alignment.Center
    ) {
        // Decorative top glow
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(400.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MintGreen.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )

        // Animated pulse ring behind logo
        Box(
            modifier = Modifier
                .size(160.dp)
                .scale(ringScale)
                .alpha(ringAlpha)
                .background(ElectricBlue.copy(alpha = 0.2f), CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "NafsiCare Brand Logo",
                modifier = Modifier
                    .size(120.dp)
                    .scale(logoScale)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "NafsiCare",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(textAlpha)
            )
        }

        // Tagline at the bottom
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "🇰🇪 Empowering Kenyan health, One step at a time",
                color = TextMuted.copy(alpha = 0.8f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp).alpha(taglineAlpha)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "v1.0.0 • NafsiCare", 
                color = TextMuted.copy(alpha = 0.5f), 
                fontSize = 11.sp,
                modifier = Modifier.alpha(taglineAlpha)
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            SplashContent(
                logoVisible = true,
                textVisible = true,
                taglineVisible = true
            )
        }
    }
}
