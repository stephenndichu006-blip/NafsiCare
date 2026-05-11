package com.stephen.nafsicare.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.stephen.nafsicare.ui.screens.auth.LoginScreen
import com.stephen.nafsicare.ui.screens.auth.RegisterScreen
import com.stephen.nafsicare.ui.screens.splash.SplashScreen
import com.stephen.nafsicare.ui.screens.Home.HomeScreen
import com.stephen.nafsicare.ui.screens.onbording.OnboardingScreen
import com.stephen.nafsicare.ui.screens.Medication.MedicationScreen
import com.stephen.nafsicare.ui.screens.tips.TipsScreen
import com.stephen.nafsicare.ui.screens.progress.ProgressScreen
import com.stephen.nafsicare.ui.screens.checkin.CheckInScreen
import com.stephen.nafsicare.ui.screens.profile.ProfileScreen

/**
 * AppNavHost defines the navigation structure for NafsiCare.
 * Task 3: Added premium Fade-through and Scale transitions for a 100% winning UX.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        // Global transition animations
        enterTransition = {
            fadeIn(animationSpec = tween(500)) + scaleIn(initialScale = 0.92f, animationSpec = tween(500))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(500))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(500)) + scaleIn(initialScale = 0.92f, animationSpec = tween(500))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(500))
        }
    ) {
        composable(SPLASH) { SplashScreen(navController) }
        composable(ONBOARDING) { OnboardingScreen(navController) }
        composable(LOGIN) { LoginScreen(navController) }
        composable(REGISTER) { RegisterScreen(navController) }
        composable(HOME) { HomeScreen(navController) }
        composable(CHECKIN) { CheckInScreen(navController) }
        composable(PROGRESS) { ProgressScreen(navController) }
        composable(TIPS) { TipsScreen(navController) }
        composable(MEDICATION) { MedicationScreen(navController) }
        composable(PROFILE) { ProfileScreen(navController) }
    }
}
