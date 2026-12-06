package io.github.sinatoe.slideclick.remote.domain

import kotlinx.coroutines.flow.StateFlow

interface RemoteConnection {
    val status: StateFlow<RemoteStatus>

    fun start()

    fun stop()

    fun sendCommand(command: RemoteCommand)
}
