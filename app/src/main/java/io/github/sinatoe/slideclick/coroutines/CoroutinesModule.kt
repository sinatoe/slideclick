package io.github.sinatoe.slideclick.coroutines

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val coroutinesModule = module {
    single { CoroutineScope(Dispatchers.Default + SupervisorJob()) }
}
