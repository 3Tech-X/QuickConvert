package com.three.tech.quickconvert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.three.tech.quickconvert.navigation.QCNavigation
import com.three.tech.quickconvert.ui.AnimatedSplashScreen
import com.three.tech.quickconvert.ui.theme.QuickConvertTheme
import com.three.tech.quickconvert.viewmodel.AppEntryViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        installSplashScreen().apply {
            setKeepOnScreenCondition { false }
        }

        enableEdgeToEdge()
        setContent {
            var showSplashScreen by rememberSaveable { mutableStateOf(true) }
            val appEntryViewModel: AppEntryViewModel = hiltViewModel()
            val shouldShowOnboarding by appEntryViewModel.shouldShowOnboarding.collectAsState()

            QuickConvertTheme {
                Crossfade(
                    targetState = showSplashScreen,
                    animationSpec = tween(durationMillis = 300),
                    label = "splash_to_content",
                ) { isSplashVisible ->
                    if (isSplashVisible) {
                        AnimatedSplashScreen(
                            onAnimationComplete = {
                                showSplashScreen = false
                            },
                        )
                    } else {
                        QCNavigation(
                            context = this@MainActivity,
                            showOnboarding = shouldShowOnboarding,
                            onOnboardingComplete = {
                                appEntryViewModel.completeOnboarding()
                            },
                        )
                    }
                }
            }
        }
    }
}
