package com.stephen.nafsicare.ui.screens.onbording

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.stephen.nafsicare.navigation.LOGIN
import com.stephen.nafsicare.navigation.ONBOARDING
import com.stephen.nafsicare.ui.theme.*

/**
 * OnboardingPage model to hold slide information.
 */
data class OnboardingPage(
    val icon: String,
    val title: String,
    val description: String,
    val color: Color,
    val gradientColors: List<Color>
)

/**
 * OnboardingScreen introduces the user to the app's core features.
 * Task 2: Added Haptic Feedback for navigation buttons.
 */
@Composable
fun OnboardingScreen(navController: NavController) {
    val haptic = LocalHapticFeedback.current
    val pages = listOf(
        OnboardingPage(
            icon = "✦",
            title = "Welcome to NafsiCare",
            description = "Your personal health companion built for a better, healthier you.",
            color = MintGreen,
            gradientColors = listOf(MintGreen.copy(alpha = 0.3f), Color.Transparent)
        ),
        OnboardingPage(
            icon = "📊",
            title = "Track Your Wellness",
            description = "Automatically monitor your sleep, activity, and hydration. Watch your health index grow as you build better habits.",
            color = ElectricBlue,
            gradientColors = listOf(ElectricBlue.copy(alpha = 0.3f), Color.Transparent)
        ),
        OnboardingPage(
            icon = "🔒",
            title = "Private & Secure",
            description = "Your health data is encrypted and remains private. You are in total control of your information.",
            color = WarningAmber,
            gradientColors = listOf(WarningAmber.copy(alpha = 0.3f), Color.Transparent)
        )
    )

    var currentPage by remember { mutableStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "float")
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .background(
                    Brush.radialGradient(
                        colors = pages[currentPage].gradientColors,
                        radius = 600f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Box(
                modifier = Modifier
                    .size(140.dp)
                    .offset(y = floatAnim.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                pages[currentPage].color,
                                pages[currentPage].color.copy(alpha = 0.6f)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(NavyMedium, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pages[currentPage].icon,
                        fontSize = 52.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (currentPage == index) 28.dp else 8.dp)
                            .background(
                                if (currentPage == index) pages[currentPage].color
                                else TextMuted.copy(alpha = 0.4f),
                                RoundedCornerShape(3.dp)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = pages[currentPage].title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = pages[currentPage].description,
                color = TextMuted,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            if (currentPage < pages.size - 1) {
                Button(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentPage++ 
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = pages[currentPage].color
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Next →",
                        color = NavyDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        navController.navigate(LOGIN) {
                            popUpTo(ONBOARDING) { inclusive = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Skip",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                }
            } else {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(LOGIN) {
                            popUpTo(ONBOARDING) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintGreen
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Get Started",
                        color = NavyDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Empowering your health journey, one day at a time",
                    color = TextMuted.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun OnboardingScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            OnboardingScreen(navController = rememberNavController())
        }
    }
}
