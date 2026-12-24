package io.github.sinatoe.slideclick.remote.ui

import android.view.KeyEvent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import io.github.sinatoe.slideclick.R
import io.github.sinatoe.slideclick.remote.domain.RemoteCommand
import io.github.sinatoe.slideclick.remote.domain.RemoteStatus
import io.github.sinatoe.slideclick.theme.ui.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun RemoteControlsScreen(
    state: RemoteControlsState,
    onAction: (RemoteControlsAction) -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val view = LocalView.current
    val hapticFeedback = LocalHapticFeedback.current
    val currentOnAction by rememberUpdatedState(onAction)
    val scope = rememberCoroutineScope()
    val previousInteractionSource = remember { MutableInteractionSource() }
    val nextInteractionSource = remember { MutableInteractionSource() }

    if (state.interceptVolumeKeys) {
        DisposableEffect(Unit) {
            val listener = ViewCompat.OnUnhandledKeyEventListenerCompat { _, event ->
                val [command, interactionSource] = when (event.keyCode) {
                    KeyEvent.KEYCODE_VOLUME_UP -> {
                        RemoteCommand.PreviousSlide to previousInteractionSource
                    }

                    KeyEvent.KEYCODE_VOLUME_DOWN -> {
                        RemoteCommand.NextSlide to nextInteractionSource
                    }

                    else -> return@OnUnhandledKeyEventListenerCompat false
                }

                if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                    currentOnAction(RemoteControlsAction.SendCommand(command))
                    scope.launch {
                        val press = PressInteraction.Press(pressPosition = Offset.Unspecified)
                        interactionSource.emit(press)
                        delay(150.milliseconds)
                        interactionSource.emit(PressInteraction.Release(press))
                    }
                }

                true
            }

            ViewCompat.addOnUnhandledKeyEventListener(view, listener)

            onDispose {
                ViewCompat.removeOnUnhandledKeyEventListener(view, listener)
            }
        }
    }

    Scaffold(
        modifier = Modifier.then(
            if (state.status is RemoteStatus.Connected) Modifier.keepScreenOn() else Modifier,
        ),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.remote_controls_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToSettings,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription =
                                stringResource(R.string.remote_controls_settings_description),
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
            FilledIconToggleButton(
                checked = state.status is RemoteStatus.Active,
                onCheckedChange = { checked ->
                    onAction(
                        if (checked) {
                            RemoteControlsAction.StartConnection
                        } else {
                            RemoteControlsAction.StopConnection
                        },
                    )
                },
                modifier = Modifier.size(IconButtonDefaults.mediumContainerSize()),
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
                shapes = IconButtonDefaults.toggleableShapes(
                    shape = IconButtonDefaults.mediumRoundShape,
                    checkedShape = IconButtonDefaults.mediumSelectedRoundShape,
                    pressedShape = IconButtonDefaults.mediumPressedShape,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mode_off_on),
                    contentDescription =
                        stringResource(R.string.remote_controls_toggle_connection_description),
                    modifier = Modifier.size(IconButtonDefaults.mediumIconSize),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = when (val status = state.status) {
                    RemoteStatus.Off -> {
                        stringResource(R.string.remote_controls_status_off_title)
                    }

                    RemoteStatus.Waiting -> {
                        stringResource(R.string.remote_controls_status_waiting_title)
                    }

                    is RemoteStatus.Connected if (status.deviceName != null) -> {
                        stringResource(
                            R.string.remote_controls_status_connected_to_title,
                            status.deviceName,
                        )
                    }

                    is RemoteStatus.Connected -> {
                        stringResource(R.string.remote_controls_status_connected_title)
                    }
                },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(
                    when (state.status) {
                        RemoteStatus.Off -> R.string.remote_controls_status_off_subtitle
                        RemoteStatus.Waiting -> R.string.remote_controls_status_waiting_subtitle
                        is RemoteStatus.Connected -> {
                            R.string.remote_controls_status_connected_subtitle
                        }
                    },
                ),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.weight(1f))

            CompositionLocalProvider(
                LocalLayoutDirection provides
                        if (state.leftHandedLayout) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onAction(RemoteControlsAction.SendCommand(RemoteCommand.PreviousSlide))
                        },
                        enabled = state.status is RemoteStatus.Connected,
                        modifier = Modifier.size(
                            IconButtonDefaults.extraLargeContainerSize(
                                IconButtonDefaults.IconButtonWidthOption.Narrow,
                            ),
                        ),
                        interactionSource = previousInteractionSource,
                        shapes = IconButtonShapes(
                            shape = IconButtonDefaults.extraLargeRoundShape,
                            pressedShape = IconButtonDefaults.extraLargePressedShape,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_left),
                            contentDescription =
                                stringResource(R.string.remote_controls_previous_slide_description),
                            modifier = Modifier.size(IconButtonDefaults.extraLargeIconSize),
                        )
                    }

                    FilledIconButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onAction(RemoteControlsAction.SendCommand(RemoteCommand.NextSlide))
                        },
                        enabled = state.status is RemoteStatus.Connected,
                        modifier = Modifier.size(
                            IconButtonDefaults.extraLargeContainerSize(
                                IconButtonDefaults.IconButtonWidthOption.Wide,
                            ),
                        ),
                        interactionSource = nextInteractionSource,
                        shapes = IconButtonShapes(
                            shape = IconButtonDefaults.extraLargeRoundShape,
                            pressedShape = IconButtonDefaults.extraLargePressedShape,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription =
                                stringResource(R.string.remote_controls_next_slide_description),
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
            state = RemoteControlsState(
                status = status,
                interceptVolumeKeys = false,
                leftHandedLayout = false,
            ),
            onAction = {},
            onNavigateToSettings = {},
        )
    }
}

@Preview
@Composable
private fun RemoteControlsScreenLeftHandedPreview() {
    AppTheme {
        RemoteControlsScreen(
            state = RemoteControlsState(
                status = RemoteStatus.Connected(deviceName = "Alice's PC"),
                interceptVolumeKeys = false,
                leftHandedLayout = true,
            ),
            onAction = {},
            onNavigateToSettings = {},
        )
    }
}
