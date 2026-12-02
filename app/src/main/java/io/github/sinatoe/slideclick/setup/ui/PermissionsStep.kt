package io.github.sinatoe.slideclick.setup.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import io.github.sinatoe.slideclick.theme.ui.AppTheme

@Composable
fun PermissionsStep(onBluetoothGranted: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var showDeniedDialog by remember { mutableStateOf(false) }
    val currentOnBluetoothGranted by rememberUpdatedState(onBluetoothGranted)

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return@rememberLauncherForActivityResult
        }

        val isGranted = results[Manifest.permission.BLUETOOTH_CONNECT] == true

        if (isGranted) {
            currentOnBluetoothGranted()
            return@rememberLauncherForActivityResult
        }

        val shouldShowRationale = activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(
                it,
                Manifest.permission.BLUETOOTH_CONNECT,
            )
        } ?: true

        showDeniedDialog = !shouldShowRationale
    }

    PermissionsStepContent(
        requestsNotifications = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        showDeniedDialog = showDeniedDialog,
        onRequestGrant = {
            permissionLauncher.launch(
                buildList {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        add(Manifest.permission.BLUETOOTH_CONNECT)
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }.toTypedArray(),
            )
        },
        onOpenSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                },
            )
        },
        onDismissDeniedDialog = { showDeniedDialog = false },
    )
}

@Composable
private fun PermissionsStepContent(
    requestsNotifications: Boolean,
    showDeniedDialog: Boolean,
    onRequestGrant: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissDeniedDialog: () -> Unit,
) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding)
                .padding(16.dp),
        ) {
            Spacer(Modifier.weight(1f))

            Text(
                text = "Allow access",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMedium,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildString {
                    append("Nearby devices permission is needed to use Bluetooth.")

                    if (requestsNotifications) {
                        append(" Notifications are optional.")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onRequestGrant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Grant")
            }
        }
    }

    if (showDeniedDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeniedDialog,
            title = {
                Text(text = "Permission denied")
            },
            text = {
                Text(text = "Allow Nearby devices in settings to continue.")
            },
            dismissButton = {
                TextButton(onClick = onDismissDeniedDialog) {
                    Text(text = "Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onOpenSettings()
                        onDismissDeniedDialog()
                    },
                ) {
                    Text(text = "Open settings")
                }
            },
        )
    }
}

private class ShowDeniedDialogPreviewProvider : PreviewParameterProvider<Boolean> {
    override val values: Sequence<Boolean> = sequenceOf(false, true)
}

@Preview
@Composable
private fun PermissionsStepPreview(
    @PreviewParameter(ShowDeniedDialogPreviewProvider::class) showDeniedDialog: Boolean,
) {
    AppTheme {
        PermissionsStepContent(
            requestsNotifications = true,
            showDeniedDialog = showDeniedDialog,
            onRequestGrant = {},
            onOpenSettings = {},
            onDismissDeniedDialog = {},
        )
    }
}
