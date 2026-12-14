package io.github.sinatoe.slideclick.remote.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.sinatoe.slideclick.preferences.domain.PreferencesRepository
import io.github.sinatoe.slideclick.remote.domain.RemoteConnection
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class RemoteViewModel(
    private val connection: RemoteConnection,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    val controlsState = combine(
        connection.status,
        preferencesRepository.data,
    ) { status, preferences ->
        RemoteControlsState(
            status = status,
            interceptVolumeKeys = status is RemoteStatus.Connected && preferences.useVolumeButtons,
            leftHandedLayout = preferences.leftHandedLayout,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = RemoteControlsState(
                status = connection.status.value,
                interceptVolumeKeys = false,
                leftHandedLayout = preferencesRepository.data.value.leftHandedLayout,
            ),
        )

    val settingsState = preferencesRepository.data
        .map { preferences ->
            RemoteSettingsState(
                useVolumeButtons = preferences.useVolumeButtons,
                leftHandedLayout = preferences.leftHandedLayout,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = RemoteSettingsState(
                useVolumeButtons = preferencesRepository.data.value.useVolumeButtons,
                leftHandedLayout = preferencesRepository.data.value.leftHandedLayout,
            ),
        )

    fun handleControlsAction(action: RemoteControlsAction) {
        when (action) {
            RemoteControlsAction.StartConnection -> connection.start()
            RemoteControlsAction.StopConnection -> connection.stop()
            is RemoteControlsAction.SendCommand -> connection.sendCommand(action.command)
        }
    }

    fun handleSettingsAction(action: RemoteSettingsAction) {
        viewModelScope.launch {
            preferencesRepository.update { preferences ->
                when (action) {
                    is RemoteSettingsAction.SetUseVolumeButtons -> {
                        preferences.copy(useVolumeButtons = action.enabled)
                    }

                    is RemoteSettingsAction.SetLeftHandedLayout -> {
                        preferences.copy(leftHandedLayout = action.enabled)
                    }
                }
            }
        }
    }
}
