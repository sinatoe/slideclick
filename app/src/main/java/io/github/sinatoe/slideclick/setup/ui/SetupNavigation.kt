package io.github.sinatoe.slideclick.setup.ui

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sinatoe.slideclick.remote.ui.RemoteNavigation
import org.koin.androidx.compose.koinViewModel

private enum class SetupScreen {
    Onboarding,
    Permissions,
    Done,
}

@Composable
fun SetupNavigation(viewModel: SetupViewModel = koinViewModel()) {
    val context = LocalContext.current
    val isBluetoothSupported = remember {
        context.getSystemService<BluetoothManager>()?.adapter != null
    }

    if (!isBluetoothSupported) {
        SetupUnsupportedScreen()
        return
    }

    val isOnboardingComplete by viewModel.isOnboardingComplete.collectAsStateWithLifecycle()
    var isBluetoothPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.BLUETOOTH_CONNECT,
                    ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val currentScreen = when {
        !isOnboardingComplete -> SetupScreen.Onboarding
        !isBluetoothPermissionGranted -> SetupScreen.Permissions
        else -> SetupScreen.Done
    }
    val slideAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = slideAnimationSpec,
            ) togetherWith slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = slideAnimationSpec,
            )
        },
    ) { screen ->
        when (screen) {
            SetupScreen.Onboarding -> {
                SetupOnboardingScreen(onContinue = viewModel::completeOnboarding)
            }

            SetupScreen.Permissions -> {
                SetupPermissionsScreen(
                    onBluetoothGranted = { isBluetoothPermissionGranted = true },
                )
            }

            SetupScreen.Done -> {
                RemoteNavigation()
            }
        }
    }
}
