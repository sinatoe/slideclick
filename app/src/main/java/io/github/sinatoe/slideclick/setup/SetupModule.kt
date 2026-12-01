package io.github.sinatoe.slideclick.setup

import io.github.sinatoe.slideclick.setup.ui.SetupViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val setupModule = module {
    viewModelOf(::SetupViewModel)
}
