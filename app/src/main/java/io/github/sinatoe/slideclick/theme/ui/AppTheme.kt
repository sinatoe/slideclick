package io.github.sinatoe.slideclick.theme.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.materialkolor.material3.rememberDynamicColorScheme

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = rememberDynamicColorScheme(
            seedColor = Color(0xFF0EA5E9),
            isDark = true,
            isAmoled = true,
        ),
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
