package io.github.sinatoe.slideclick.remote.ui

import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.sinatoe.slideclick.R
import io.github.sinatoe.slideclick.theme.ui.AppTheme

private object SegmentedShapes {
    val first: ListItemShapes
        @Composable get() = ListItemDefaults.segmentedShapes(index = 0, count = 2)

    val last: ListItemShapes
        @Composable get() = ListItemDefaults.segmentedShapes(index = 1, count = 2)
}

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
                            contentDescription =
                                stringResource(R.string.remote_settings_back_description),
                        )
                    }
                },
                title = { Text(text = stringResource(R.string.remote_settings_title)) },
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
            SegmentedListItem(
                checked = state.useVolumeButtons,
                onCheckedChange = { checked ->
                    onAction(RemoteSettingsAction.SetUseVolumeButtons(checked))
                },
                colors = itemColors,
                shapes = SegmentedShapes.first,
                content = {
                    Text(text = stringResource(R.string.remote_settings_volume_buttons_title))
                },
                supportingContent = {
                    Text(text = stringResource(R.string.remote_settings_volume_buttons_subtitle))
                },
                trailingContent = {
                    Switch(
                        checked = state.useVolumeButtons,
                        onCheckedChange = null,
                    )
                },
            )

            Spacer(modifier = Modifier.height(ListItemDefaults.SegmentedGap))

            SegmentedListItem(
                checked = state.leftHandedLayout,
                onCheckedChange = { checked ->
                    onAction(RemoteSettingsAction.SetLeftHandedLayout(checked))
                },
                colors = itemColors,
                shapes = SegmentedShapes.last,
                content = {
                    Text(text = stringResource(R.string.remote_settings_left_handed_title))
                },
                trailingContent = {
                    Switch(
                        checked = state.leftHandedLayout,
                        onCheckedChange = null,
                    )
                },
            )

            Spacer(modifier = Modifier.height(16.dp))

            SegmentedListItem(
                onClick = { uriHandler.openUri(GithubUrl) },
                colors = itemColors,
                shapes = SegmentedShapes.first,
                content = {
                    Text(text = stringResource(R.string.remote_settings_github_title))
                },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_open_in_new),
                        contentDescription =
                            stringResource(R.string.remote_settings_external_link_description),
                    )
                },
            )

            Spacer(modifier = Modifier.height(ListItemDefaults.SegmentedGap))

            SegmentedListItem(
                colors = itemColors,
                shapes = SegmentedShapes.last,
                content = { Text(text = stringResource(R.string.remote_settings_version_title)) },
                supportingContent = {
                    Text(
                        text = appVersion
                            ?: stringResource(R.string.remote_settings_version_unknown),
                    )
                },
            )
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
