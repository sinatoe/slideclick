package io.github.sinatoe.slideclick.remote.ui

import io.github.sinatoe.slideclick.remote.domain.RemoteStatus

data class RemoteControlsState(
    val status: RemoteStatus,
    val interceptVolumeKeys: Boolean,
    val leftHandedLayout: Boolean,
)
