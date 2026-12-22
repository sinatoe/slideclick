package io.github.sinatoe.slideclick.theme.ui

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.material3.rememberDynamicColorScheme

private val ThemeSeedColor = Color(0xFF0EA5E9)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = rememberDynamicColorScheme(
            seedColor = ThemeSeedColor,
            isDark = true,
            style = PaletteStyle.Vibrant,
        ),
        content = content,
    )
}
