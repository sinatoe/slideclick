package io.github.sinatoe.slideclick.remote.domain

sealed interface RemoteStatus {
    data object BluetoothUnsupported : RemoteStatus

    data object Off : RemoteStatus

    sealed interface Active : RemoteStatus

    data object Waiting : Active

    data class Connected(val deviceName: String?) : Active
}
