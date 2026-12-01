package io.github.sinatoe.slideclick.setup.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.sinatoe.slideclick.preferences.domain.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class SetupViewModel(private val preferencesRepository: PreferencesRepository) : ViewModel() {
    val isOnboardingComplete = preferencesRepository.data
        .map { it.isOnboardingComplete }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = preferencesRepository.data.value.isOnboardingComplete,
        )

    fun setOnboardingComplete() {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(isOnboardingComplete = true) }
        }
    }
}
