package io.github.sinatoe.slideclick.remote.data

import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow

class RemoteConnectionBridge {
    val status = MutableStateFlow<RemoteStatus>(RemoteStatus.Off)

    val commandChannel = Channel<RemoteCommand>()
}
