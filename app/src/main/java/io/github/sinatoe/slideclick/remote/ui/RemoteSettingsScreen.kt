package io.github.sinatoe.slideclick.remote.ui

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.sinatoe.slideclick.R
import io.github.sinatoe.slideclick.theme.ui.AppTheme

private const val GithubUrl = "https://github.com/sinatoe/slideclick"

@Composable
fun RemoteSettingsScreen(
    state: RemoteSettingsState,
    onAction: (RemoteSettingsAction) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val appVersion = remember {
        try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }

            packageInfo?.versionName
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }

    RemoteSettingsScreenContent(
        state = state,
        appVersion = appVersion,
        onAction = onAction,
        onNavigateBack = onNavigateBack,
    )
}

@Composable
private fun RemoteSettingsScreenContent(
    state: RemoteSettingsState,
    appVersion: String? = null,
    onAction: (RemoteSettingsAction) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    )
    val uriHandler = LocalUriHandler.current

    Scaffold(
        modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                scrollBehavior = topAppBarScrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                        )
                    }
                },
                title = { Text(text = "Settings") },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(16.dp),
        ) {
            SegmentedGroup {
                item { shapes ->
                    SegmentedListItem(
                        checked = state.useVolumeButtons,
                        onCheckedChange = { checked ->
                            onAction(RemoteSettingsAction.SetUseVolumeButtons(checked))
                        },
                        colors = itemColors,
                        shapes = shapes,
                        content = { Text(text = "Use volume buttons") },
                        supportingContent = { Text(text = "Up for previous, down for next") },
                        trailingContent = {
                            Switch(
                                checked = state.useVolumeButtons,
                                onCheckedChange = null,
                            )
                        },
                    )
                }

                item { shapes ->
                    SegmentedListItem(
                        checked = state.leftHandedLayout,
                        onCheckedChange = { checked ->
                            onAction(RemoteSettingsAction.SetLeftHandedLayout(checked))
                        },
                        colors = itemColors,
                        shapes = shapes,
                        content = { Text(text = "Left-handed layout") },
                        trailingContent = {
                            Switch(
                                checked = state.leftHandedLayout,
                                onCheckedChange = null,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SegmentedGroup {
                item { shapes ->
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(GithubUrl) },
                        colors = itemColors,
                        shapes = shapes,
                        content = { Text(text = "View on GitHub") },
                        trailingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_open_in_new),
                                contentDescription = "External link",
                            )
                        },
                    )
                }

                item { shapes ->
                    SegmentedListItem(
                        colors = itemColors,
                        shapes = shapes,
                        content = { Text(text = "App version") },
                        supportingContent = { Text(text = appVersion ?: "Unknown") },
                    )
                }
            }
        }
    }
}

private class SegmentedGroupScope {
    val items = mutableListOf<@Composable (ListItemShapes) -> Unit>()

    fun item(content: @Composable (ListItemShapes) -> Unit) {
        items.add(content)
    }
}

@Composable
private fun SegmentedGroup(content: SegmentedGroupScope.() -> Unit) {
    val scope = SegmentedGroupScope().apply(content)

    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        scope.items.forEachIndexed { index, itemContent ->
            itemContent(ListItemDefaults.segmentedShapes(index = index, count = scope.items.size))
        }
    }
}

@Preview
@Composable
private fun RemoteSettingsScreenPreview() {
    AppTheme {
        RemoteSettingsScreenContent(
            state = RemoteSettingsState(
                useVolumeButtons = true,
                leftHandedLayout = false,
            ),
            onAction = {},
            onNavigateBack = {},
        )
    }
}
