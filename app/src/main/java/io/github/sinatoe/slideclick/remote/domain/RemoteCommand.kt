package io.github.sinatoe.slideclick.remote.domain

enum class RemoteCommand(val keyCode: Byte) {
    PreviousSlide(keyCode = 0x4B),
    NextSlide(keyCode = 0x4E),
}
