package com.three.tech.quickconvert.navigation

import android.app.Activity
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.three.tech.quickconvert.screens.onboarding.OnboardingScreen

const val HOME_SCREEN = "home_page"

@Composable
fun QCNavigation(
    context: Activity,
    showOnboarding: Boolean = false,
    onOnboardingComplete: () -> Unit = {},
) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (showOnboarding) QCComponentRoute.Onboarding.route else HOME_SCREEN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        composable(
            route = QCComponentRoute.Onboarding.route,
            exitTransition = { fadeOut(animationSpec = tween(250)) },
        ) {
            OnboardingScreen(
                onFinishOnboarding = {
                    onOnboardingComplete()
                    navController.navigate(HOME_SCREEN) {
                        popUpTo(QCComponentRoute.Onboarding.route) {
                            inclusive = true
                        }
                    }
                },
                onExitApp = {
                    context.finish()
                },
            )
        }
        qcNavigation(navController, context)
    }
}

fun NavGraphBuilder.qcNavigation(
    navController: NavController,
    context: Activity,
) {
    navigation(
        startDestination = QCComponentRoute.Home.route,
        route = HOME_SCREEN,
        enterTransition = { fadeIn(animationSpec = tween(250)) },
    ) {
        navigationScreens(navController, context)
    }
}
