package io.github.sinatoe.slideclick.clicker

import io.github.sinatoe.slideclick.clicker.data.ClickerService
import io.github.sinatoe.slideclick.clicker.ui.ClickerViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val clickerModule = module {
    singleOf(ClickerService::connectionFlow)
    viewModelOf(::ClickerViewModel)
}
