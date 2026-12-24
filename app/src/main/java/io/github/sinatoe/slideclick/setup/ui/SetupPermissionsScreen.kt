package io.github.sinatoe.slideclick.setup.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import io.github.sinatoe.slideclick.R
import io.github.sinatoe.slideclick.theme.ui.AppTheme

@Composable
fun SetupPermissionsScreen(onBluetoothGranted: () -> Unit) {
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

    SetupPermissionsScreenContent(
        requestsNotifications = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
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
    )

    if (showDeniedDialog) {
        PermissionDeniedDialog(
            onDismissRequest = { showDeniedDialog = false },
            onOpenSettings = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    },
                )
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SetupPermissionsScreenContent(
    requestsNotifications: Boolean,
    onRequestGrant: () -> Unit,
) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_security),
                contentDescription = null,
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialShapes.Cookie12Sided.toShape(),
                    )
                    .padding(24.dp)
                    .size(48.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.setup_permissions_title),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMediumEmphasized,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    if (requestsNotifications) {
                        R.string.setup_permissions_description_bluetooth_and_notifications
                    } else {
                        R.string.setup_permissions_description_bluetooth_only
                    },
                ),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRequestGrant,
                modifier = Modifier.heightIn(min = ButtonDefaults.MediumContainerHeight),
                contentPadding = ButtonDefaults.MediumContentPadding,
                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
            ) {
                Text(
                    text = stringResource(R.string.setup_permissions_action_grant),
                    textAlign = TextAlign.Center,
                    style = ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight),
                )
            }
        }
    }
}

@Composable
private fun PermissionDeniedDialog(
    onDismissRequest: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = stringResource(R.string.setup_permissions_denied_dialog_title)) },
        text = { Text(text = stringResource(R.string.setup_permissions_denied_dialog_message)) },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(R.string.setup_permissions_denied_dialog_cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onOpenSettings()
                    onDismissRequest()
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(R.string.setup_permissions_denied_dialog_open_settings))
            }
        },
    )
}

private class ShowDialogPreviewProvider : PreviewParameterProvider<Boolean> {
    override val values: Sequence<Boolean> = sequenceOf(false, true)

    override fun getDisplayName(index: Int): String? = when (index) {
        0 -> "Default"
        1 -> "With dialog"
        else -> null
    }
}

@Preview
@Composable
private fun SetupPermissionsScreenPreview(
    @PreviewParameter(ShowDialogPreviewProvider::class) showDialog: Boolean,
) {
    AppTheme {
        SetupPermissionsScreenContent(
            requestsNotifications = true,
            onRequestGrant = {},
        )

        if (showDialog) {
            PermissionDeniedDialog(
                onDismissRequest = {},
                onOpenSettings = {},
            )
        }
    }
}
