package io.github.sinatoe.slideclick.remote.data

import android.content.Context
import android.content.Intent
import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteConnection
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidRemoteConnection(private val context: Context) : RemoteConnection {
    private val intent = Intent(context, RemoteConnectionService::class.java)

    private val _status = MutableStateFlow<RemoteStatus>(RemoteStatus.Off)
    override val status: StateFlow<RemoteStatus> = _status.asStateFlow()

    private val _commands = MutableSharedFlow<RemoteCommand>(extraBufferCapacity = 16)
    val commands = _commands.asSharedFlow()

    override fun start() {
        context.startForegroundService(intent)
    }

    override fun stop() {
        context.stopService(intent)
    }

    fun setStatus(status: RemoteStatus) {
        _status.value = status
    }

    override fun sendCommand(command: RemoteCommand) {
        _commands.tryEmit(command)
    }
}
