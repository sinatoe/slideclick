package io.github.sinatoe.slideclick.remote.ui

import io.github.sinatoe.slideclick.remote.domain.RemoteCommand

sealed interface RemoteControlsAction {
    data object StartConnection : RemoteControlsAction

    data object StopConnection : RemoteControlsAction

    data class SendCommand(val command: RemoteCommand) : RemoteControlsAction
}
