package io.github.sinatoe.slideclick.remote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.sinatoe.slideclick.R
import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import io.github.sinatoe.slideclick.theme.ui.AppTheme

@Composable
fun RemoteControlsScreen(
    status: RemoteStatus,
    onNavigateToSettings: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onSendCommand: (RemoteCommand) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Slideclick") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = "Settings",
                        )
                    }
                },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconToggleButton(
                checked = status is RemoteStatus.Active,
                onCheckedChange = { checked ->
                    if (checked) onStart() else onStop()
                },
                modifier = Modifier.size(IconButtonDefaults.mediumContainerSize()),
                colors = IconButtonDefaults.iconToggleButtonVibrantColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    checkedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                shapes = IconButtonDefaults.toggleableShapes(
                    shape = IconButtonDefaults.mediumRoundShape,
                    checkedShape = IconButtonDefaults.mediumSelectedRoundShape,
                    pressedShape = IconButtonDefaults.mediumPressedShape,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mode_off_on),
                    contentDescription = "Remote connection",
                    modifier = Modifier.size(IconButtonDefaults.mediumIconSize),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = when (status) {
                    RemoteStatus.Off -> "Remote is off"
                    RemoteStatus.Waiting -> "Waiting for a device"
                    is RemoteStatus.Connected if (status.deviceName == null) -> "Connected"
                    is RemoteStatus.Connected -> "Connected to ${status.deviceName}"
                },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = when (status) {
                    RemoteStatus.Off -> "Start when you’re ready to connect"
                    RemoteStatus.Waiting -> "Connect via Bluetooth with your computer"
                    is RemoteStatus.Connected -> "Remote input is active"
                },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.weight(1f))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onSendCommand(RemoteCommand.PreviousSlide)
                        },
                        enabled = status is RemoteStatus.Connected,
                        modifier = Modifier.size(
                            IconButtonDefaults.extraLargeContainerSize(
                                IconButtonDefaults.IconButtonWidthOption.Narrow,
                            ),
                        ),
                        shapes = IconButtonShapes(
                            shape = IconButtonDefaults.extraLargeRoundShape,
                            pressedShape = IconButtonDefaults.extraLargePressedShape,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_left),
                            contentDescription = "Previous slide",
                            modifier = Modifier.size(IconButtonDefaults.extraLargeIconSize),
                        )
                    }

                    FilledIconButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onSendCommand(RemoteCommand.NextSlide)
                        },
                        enabled = status is RemoteStatus.Connected,
                        modifier = Modifier.size(
                            IconButtonDefaults.extraLargeContainerSize(
                                IconButtonDefaults.IconButtonWidthOption.Wide,
                            ),
                        ),
                        shapes = IconButtonShapes(
                            shape = IconButtonDefaults.extraLargeRoundShape,
                            pressedShape = IconButtonDefaults.extraLargePressedShape,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription = "Next slide",
                            modifier = Modifier.size(IconButtonDefaults.extraLargeIconSize),
                        )
                    }
                }
            }
        }
    }
}

private class RemoteStatusPreviewProvider : PreviewParameterProvider<RemoteStatus> {
    override val values: Sequence<RemoteStatus> = sequenceOf(
        RemoteStatus.Off,
        RemoteStatus.Waiting,
        RemoteStatus.Connected(deviceName = "Alice's PC"),
    )

    override fun getDisplayName(index: Int): String? = when (index) {
        0 -> "Off"
        1 -> "Waiting"
        2 -> "Connected"
        else -> null
    }
}

@Preview
@Composable
private fun RemoteControlsScreenPreview(
    @PreviewParameter(RemoteStatusPreviewProvider::class) status: RemoteStatus,
) {
    AppTheme {
        RemoteControlsScreen(
            status = status,
            onNavigateToSettings = {},
            onStart = {},
            onStop = {},
            onSendCommand = {},
        )
    }
}
