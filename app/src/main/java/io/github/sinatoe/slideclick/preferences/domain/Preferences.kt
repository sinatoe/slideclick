package io.github.sinatoe.slideclick.preferences.domain

data class Preferences(
    val isOnboardingComplete: Boolean,
    val useVolumeButtons: Boolean,
    val leftHandedLayout: Boolean,
) {
    companion object {
        val Default = Preferences(
            isOnboardingComplete = false,
            useVolumeButtons = false,
            leftHandedLayout = false,
        )
    }
}
