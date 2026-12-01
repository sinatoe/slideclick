package io.github.sinatoe.slideclick.clicker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.sinatoe.slideclick.clicker.domain.ClickerCommand
import io.github.sinatoe.slideclick.clicker.domain.ClickerConnection
import io.github.sinatoe.slideclick.clicker.domain.ClickerStatus
import io.github.sinatoe.slideclick.preferences.domain.PreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class ClickerViewModel(
    connectionFlow: Flow<ClickerConnection?>,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val connection = connectionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    val status = connection
        .flatMapLatest { it?.status ?: flowOf(ClickerStatus.Disconnected) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = ClickerStatus.Disconnected,
        )

    val keepScreenOn = combine(
        status,
        preferencesRepository.data,
    ) { status, preferences ->
        status is ClickerStatus.Connected && preferences.keepScreenOn
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = false,
        )

    fun sendCommand(command: ClickerCommand) {
        connection.value?.sendCommand(command)
    }
}
