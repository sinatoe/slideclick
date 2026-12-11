package io.github.sinatoe.slideclick.remote.data

import android.bluetooth.BluetoothManager
import android.content.Context
import androidx.core.content.getSystemService
import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow

class RemoteConnectionBridge(context: Context) {
    val status = MutableStateFlow(
        if (context.getSystemService<BluetoothManager>()?.adapter == null) {
            RemoteStatus.BluetoothUnsupported
        } else {
            RemoteStatus.Off
        },
    )

    val commandChannel = Channel<RemoteCommand>()
}
