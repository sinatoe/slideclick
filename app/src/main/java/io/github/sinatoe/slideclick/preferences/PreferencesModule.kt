package io.github.sinatoe.slideclick.preferences

import io.github.sinatoe.slideclick.preferences.data.DataStorePreferencesRepository
import io.github.sinatoe.slideclick.preferences.domain.PreferencesRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val preferencesModule = module {
    singleOf(::DataStorePreferencesRepository) bind PreferencesRepository::class
}
