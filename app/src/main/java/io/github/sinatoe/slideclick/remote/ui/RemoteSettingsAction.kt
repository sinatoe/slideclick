package io.github.sinatoe.slideclick.remote.ui

sealed interface RemoteSettingsAction {
    data class SetUseVolumeButtons(val enabled: Boolean) : RemoteSettingsAction

    data class SetLeftHandedLayout(val enabled: Boolean) : RemoteSettingsAction
}
