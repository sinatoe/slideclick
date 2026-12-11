package io.github.sinatoe.slideclick.remote.data

import android.content.Context
import android.content.Intent
import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteConnection
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RemoteConnectionImpl(
    private val context: Context,
    private val bridge: RemoteConnectionBridge,
) : RemoteConnection {
    private val intent = Intent(context, RemoteConnectionService::class.java)

    override val status: StateFlow<RemoteStatus> = bridge.status.asStateFlow()

    override fun start() {
        if (status.value == RemoteStatus.BluetoothUnsupported) {
            return
        }
        context.startForegroundService(intent)
    }

    override fun stop() {
        context.stopService(intent)
    }

    override fun sendCommand(command: RemoteCommand) {
        bridge.commandChannel.trySend(command)
    }
}
