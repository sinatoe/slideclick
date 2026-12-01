package io.github.sinatoe.slideclick.preferences.domain

import kotlinx.coroutines.flow.StateFlow

interface PreferencesRepository {
    val data: StateFlow<Preferences>

    val isReady: StateFlow<Boolean>

    suspend fun update(transform: (Preferences) -> Preferences)
}
