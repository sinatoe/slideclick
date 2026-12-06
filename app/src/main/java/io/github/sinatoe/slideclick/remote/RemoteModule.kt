package io.github.sinatoe.slideclick.remote

import io.github.sinatoe.slideclick.remote.data.RemoteConnectionBridge
import io.github.sinatoe.slideclick.remote.data.RemoteConnectionImpl
import io.github.sinatoe.slideclick.remote.domain.RemoteConnection
import io.github.sinatoe.slideclick.remote.ui.RemoteViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val remoteModule = module {
    singleOf(::RemoteConnectionBridge)
    singleOf(::RemoteConnectionImpl) bind RemoteConnection::class
    viewModelOf(::RemoteViewModel)
}
