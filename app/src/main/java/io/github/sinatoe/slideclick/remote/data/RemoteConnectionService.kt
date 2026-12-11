package io.github.sinatoe.slideclick.remote.data

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import io.github.sinatoe.slideclick.R
import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

private const val NotificationChannelId = "connection_service"
private const val NotificationId = 1001

private const val ActionStop = "io.github.sinatoe.slideclick.ACTION_STOP"

private const val SdpName = "Slideclick"
private const val SdpDescription = "Virtual keyboard"
private const val SdpProvider = "Android"

private const val ReportIdKeyboard = 1
private val KeyboardDescriptor = intArrayOf(
    0x05, 0x01,
    0x09, 0x06,
    0xA1, 0x01,
    0x85, 0x01,
    0x05, 0x07,
    0x19, 0xE0,
    0x29, 0xE7,
    0x15, 0x00,
    0x25, 0x01,
    0x75, 0x01,
    0x95, 0x08,
    0x81, 0x02,
    0x95, 0x01,
    0x75, 0x08,
    0x81, 0x03,
    0x95, 0x05,
    0x75, 0x01,
    0x05, 0x08,
    0x19, 0x01,
    0x29, 0x05,
    0x91, 0x02,
    0x95, 0x01,
    0x75, 0x03,
    0x91, 0x03,
    0x95, 0x06,
    0x75, 0x08,
    0x15, 0x00,
    0x25, 0x65,
    0x05, 0x07,
    0x19, 0x00,
    0x29, 0x65,
    0x81, 0x00,
    0xC0,
)
    .map { it.toByte() }
    .toByteArray()

@SuppressLint("MissingPermission")
class RemoteConnectionService : LifecycleService() {
    private val bridge by inject<RemoteConnectionBridge>()

    override fun onCreate() {
        super.onCreate()

        val channel = NotificationChannel(
            NotificationChannelId,
            "Connection service",
            NotificationManager.IMPORTANCE_LOW,
        )

        getSystemService<NotificationManager>()?.createNotificationChannel(channel)

        val adapter = checkNotNull(getSystemService<BluetoothManager>()?.adapter) {
            "RemoteConnectionService started without Bluetooth support"
        }

        lifecycleScope.launch {
            try {
                adapter.hidConnectionFlow(applicationContext)
                    .onEach { connection ->
                        bridge.status.value = if (connection == null) {
                            RemoteStatus.Waiting
                        } else {
                            val [_, device] = connection
                            RemoteStatus.Connected(device.name)
                        }
                    }
                    .collectLatest { connection ->
                        if (connection != null) {
                            val [proxy, device] = connection
                            bridge.commandChannel.receiveAsFlow()
                                .collectAsHidReports(proxy, device)
                        }
                    }
            } finally {
                bridge.status.value = RemoteStatus.Off
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        if (intent?.action == ActionStop) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            packageManager.getLaunchIntentForPackage(packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, RemoteConnectionService::class.java).apply {
                action = ActionStop
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, NotificationChannelId)
            .setContentTitle("Connection service is active")
            .setSmallIcon(R.drawable.ic_notification_small)
            .setOngoing(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, "Stop", stopPendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NotificationId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE,
            )
        } else {
            startForeground(NotificationId, notification)
        }

        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
}

@SuppressLint("MissingPermission")
private fun BluetoothAdapter.hidConnectionFlow(
    context: Context,
): Flow<Pair<BluetoothHidDevice, BluetoothDevice>?> = callbackFlow {
    trySend(null)

    var currentProxy: BluetoothHidDevice? = null
    val executor = Dispatchers.Default.limitedParallelism(1).asExecutor()
    val sdp = BluetoothHidDeviceAppSdpSettings(
        SdpName,
        SdpDescription,
        SdpProvider,
        BluetoothHidDevice.SUBCLASS1_KEYBOARD,
        KeyboardDescriptor,
    )

    val callback = object : BluetoothHidDevice.Callback() {
        override fun onAppStatusChanged(
            pluggedDevice: BluetoothDevice?,
            registered: Boolean,
        ) {
            val proxy = currentProxy ?: return

            if (!registered) {
                trySend(null)
                return
            }

            if (pluggedDevice == null) {
                return
            }

            when (proxy.getConnectionState(pluggedDevice)) {
                BluetoothProfile.STATE_CONNECTED -> trySend(proxy to pluggedDevice)
                BluetoothProfile.STATE_DISCONNECTED -> proxy.connect(pluggedDevice)
                BluetoothProfile.STATE_CONNECTING, BluetoothProfile.STATE_DISCONNECTING -> {}
            }
        }

        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            val proxy = currentProxy ?: return
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> trySend(proxy to device)
                BluetoothProfile.STATE_DISCONNECTED -> trySend(null)
            }
        }
    }

    val listener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                if (!isActive) {
                    closeProfileProxy(BluetoothProfile.HID_DEVICE, proxy)
                    return
                }
                val hid = (proxy as BluetoothHidDevice).also { currentProxy = it }
                hid.registerApp(sdp, null, null, executor, callback)
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                currentProxy = null
                trySend(null)
            }
        }
    }

    getProfileProxy(context, listener, BluetoothProfile.HID_DEVICE)

    awaitClose {
        currentProxy?.let { proxy ->
            proxy.unregisterApp()
            closeProfileProxy(BluetoothProfile.HID_DEVICE, proxy)
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun Flow<RemoteCommand>.collectAsHidReports(
    proxy: BluetoothHidDevice,
    device: BluetoothDevice,
) {
    collect { command ->
        proxy.sendReport(
            device,
            ReportIdKeyboard,
            ByteArray(8).apply { set(2, command.keyCode) },
        )

        proxy.sendReport(
            device,
            ReportIdKeyboard,
            ByteArray(8),
        )
    }
}
