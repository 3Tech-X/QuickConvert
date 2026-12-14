package com.three.tech.quickconvert.viewmodel

import androidx.lifecycle.ViewModel
import com.three.tech.quickconvert.preferences.OnboardingPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AppEntryViewModel @Inject constructor(
    private val onboardingPreferences: OnboardingPreferences
) : ViewModel() {

    private val _shouldShowOnboarding = MutableStateFlow(!onboardingPreferences.isOnboardingCompleted())
    val shouldShowOnboarding: StateFlow<Boolean> = _shouldShowOnboarding.asStateFlow()

    fun completeOnboarding() {
        onboardingPreferences.setOnboardingCompleted(true)
        _shouldShowOnboarding.value = false
    }
}
