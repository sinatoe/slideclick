package io.github.sinatoe.slideclick.remote.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

private enum class RemoteScreen {
    Controls,
    Settings,
}

@Composable
fun RemoteNavigation(viewModel: RemoteViewModel = koinViewModel()) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val slideAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()

    var currentScreen by rememberSaveable { mutableStateOf(RemoteScreen.Controls) }

    BackHandler(enabled = currentScreen == RemoteScreen.Settings) {
        currentScreen = RemoteScreen.Controls
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            val slideDirection = if (targetState == RemoteScreen.Settings) {
                AnimatedContentTransitionScope.SlideDirection.Left
            } else {
                AnimatedContentTransitionScope.SlideDirection.Right
            }

            slideIntoContainer(
                towards = slideDirection,
                animationSpec = slideAnimationSpec,
            ) togetherWith slideOutOfContainer(
                towards = slideDirection,
                animationSpec = slideAnimationSpec,
            )
        },
    ) { screen ->
        when (screen) {
            RemoteScreen.Controls -> {
                RemoteControlsScreen(
                    status = status,
                    onNavigateToSettings = { currentScreen = RemoteScreen.Settings },
                    onStart = viewModel::start,
                    onStop = viewModel::stop,
                    onSendCommand = viewModel::sendCommand,
                )
            }

            RemoteScreen.Settings -> {
                RemoteSettingsScreen(onNavigateBack = { currentScreen = RemoteScreen.Controls })
            }
        }
    }
}
