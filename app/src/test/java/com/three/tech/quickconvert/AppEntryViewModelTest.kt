package com.three.tech.quickconvert

import com.three.tech.quickconvert.preferences.OnboardingPreferences
import com.three.tech.quickconvert.viewmodel.AppEntryViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppEntryViewModelTest {

    private class FakeOnboardingPreferences(
        private var completed: Boolean = false
    ) : OnboardingPreferences {
        override fun isOnboardingCompleted(): Boolean = completed

        override fun setOnboardingCompleted(completed: Boolean) {
            this.completed = completed
        }
    }

    @Test
    fun freshInstall_showsOnboarding() {
        val prefs = FakeOnboardingPreferences(completed = false)
        val viewModel = AppEntryViewModel(prefs)

        assertTrue(viewModel.shouldShowOnboarding.value)
    }

    @Test
    fun completeOnboarding_persistsAndHidesOnboarding() {
        val prefs = FakeOnboardingPreferences(completed = false)
        val viewModel = AppEntryViewModel(prefs)

        viewModel.completeOnboarding()

        assertTrue(prefs.isOnboardingCompleted())
        assertFalse(viewModel.shouldShowOnboarding.value)
    }

    @Test
    fun subsequentLaunchAfterCompletion_skipsOnboarding() {
        val prefs = FakeOnboardingPreferences(completed = true)
        val viewModel = AppEntryViewModel(prefs)

        assertFalse(viewModel.shouldShowOnboarding.value)
    }

    @Test
    fun afterClearingData_showsOnboardingAgain() {
        val prefs = FakeOnboardingPreferences(completed = true)
        val firstViewModel = AppEntryViewModel(prefs)
        assertFalse(firstViewModel.shouldShowOnboarding.value)

        // Simulate clearing app data by resetting persistence
        val clearedPrefs = FakeOnboardingPreferences(completed = false)
        val relaunchedViewModel = AppEntryViewModel(clearedPrefs)

        assertTrue(relaunchedViewModel.shouldShowOnboarding.value)
    }
}
