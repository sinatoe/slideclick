package io.github.sinatoe.slideclick.clicker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sinatoe.slideclick.R
import io.github.sinatoe.slideclick.clicker.domain.ClickerCommand
import io.github.sinatoe.slideclick.clicker.domain.ClickerStatus
import io.github.sinatoe.slideclick.theme.ui.AppTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun ClickerScreen(viewModel: ClickerViewModel = koinViewModel()) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val keepScreenOn by viewModel.keepScreenOn.collectAsStateWithLifecycle()

    ClickerScreenContent(
        status = status,
        onSendCommand = viewModel::sendCommand,
        modifier = if (keepScreenOn) Modifier.keepScreenOn() else Modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ClickerScreenContent(
    status: ClickerStatus,
    onSendCommand: (ClickerCommand) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val isConnected = status is ClickerStatus.Connected

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = stringResource(R.string.clicker_title_main))
                },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier.padding(contentPadding),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val (iconId, textId, textArgs) = when (status) {
                    ClickerStatus.Disconnected -> {
                        Triple(
                            R.drawable.ic_devices_outlined,
                            R.string.clicker_status_disconnected,
                            emptyArray(),
                        )
                    }

                    is ClickerStatus.Connected -> {
                        Triple(
                            R.drawable.ic_devices_filled,
                            R.string.clicker_status_connected,
                            arrayOf(status.deviceName),
                        )
                    }

                    ClickerStatus.Unsupported -> {
                        Triple(
                            R.drawable.ic_devices_off,
                            R.string.clicker_status_unsupported,
                            emptyArray(),
                        )
                    }
                }

                val (iconBackground, iconTint) = if (isConnected) {
                    Pair(
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                } else {
                    Pair(
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Icon(
                    painter = painterResource(iconId),
                    contentDescription = null,
                    modifier = Modifier
                        .clip(MaterialShapes.Sunny.toShape())
                        .background(iconBackground)
                        .padding(24.dp)
                        .size(32.dp),
                    tint = iconTint,
                )

                Text(
                    text = stringResource(textId, *textArgs),
                    textAlign = TextAlign.Center,
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val actions = listOf(
                        Triple(
                            ClickerCommand.BACK,
                            R.drawable.ic_chevron_backward,
                            R.string.clicker_cd_back,
                        ),
                        Triple(
                            ClickerCommand.FORWARD,
                            R.drawable.ic_chevron_forward,
                            R.string.clicker_cd_forward,
                        ),
                    )

                    actions.forEach { (command, iconId, descriptionId) ->
                        FilledTonalIconButton(
                            onClick = {
                                onSendCommand(command)
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            },
                            enabled = isConnected,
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
                                painter = painterResource(iconId),
                                contentDescription = stringResource(descriptionId),
                                modifier = Modifier.size(IconButtonDefaults.extraLargeIconSize),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ClickerScreenPreview() {
    AppTheme {
        ClickerScreenContent(
            status = ClickerStatus.Connected("Alice's PC"),
            onSendCommand = {},
        )
    }
}
