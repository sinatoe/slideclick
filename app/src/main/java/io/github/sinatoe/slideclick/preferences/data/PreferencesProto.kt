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
    val useVolumeButtons: Boolean = Preferences.Default.useVolumeButtons,
    @ProtoNumber(3)
    val leftHandedLayout: Boolean = Preferences.Default.leftHandedLayout,
) {
    fun toPreferences() = Preferences(
        isOnboardingComplete = isOnboardingComplete,
        useVolumeButtons = useVolumeButtons,
        leftHandedLayout = leftHandedLayout,
    )
}

fun Preferences.toPreferencesProto() = PreferencesProto(
    isOnboardingComplete = isOnboardingComplete,
    useVolumeButtons = useVolumeButtons,
    leftHandedLayout = leftHandedLayout,
)
