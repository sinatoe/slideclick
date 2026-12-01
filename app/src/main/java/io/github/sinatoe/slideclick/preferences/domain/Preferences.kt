package io.github.sinatoe.slideclick.preferences.domain

data class Preferences(
    val isOnboardingComplete: Boolean,
    val keepScreenOn: Boolean,
) {
    companion object {
        val Default = Preferences(
            isOnboardingComplete = false,
            keepScreenOn = true,
        )
    }
}
