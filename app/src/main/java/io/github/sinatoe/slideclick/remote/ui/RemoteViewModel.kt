package io.github.sinatoe.slideclick.remote.ui

import androidx.lifecycle.ViewModel
import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteConnection

class RemoteViewModel(private val connection: RemoteConnection) : ViewModel() {
    val status = connection.status

    fun start() {
        connection.start()
    }

    fun stop() {
        connection.stop()
    }

    fun sendCommand(command: RemoteCommand) {
        connection.sendCommand(command)
    }
}
