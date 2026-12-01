package io.github.sinatoe.slideclick.preferences.data

import io.github.sinatoe.slideclick.preferences.domain.Preferences
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class PreferencesProto(
    @ProtoNumber(1)
    val isOnboardingComplete: Boolean = Preferences.Default.isOnboardingComplete,
    @ProtoNumber(2)
    val keepScreenOn: Boolean = Preferences.Default.keepScreenOn,
) {
    fun toPreferences() = Preferences(
        isOnboardingComplete = isOnboardingComplete,
        keepScreenOn = keepScreenOn,
    )
}

fun Preferences.toPreferencesProto() = PreferencesProto(
    isOnboardingComplete = isOnboardingComplete,
    keepScreenOn = keepScreenOn,
)
