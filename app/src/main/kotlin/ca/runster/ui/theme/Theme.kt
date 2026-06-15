package ca.runster.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = RunsterOrange,
    secondary = RunsterOrangeLight,
    tertiary = RunsterOrangeDark,
    background = RunsterOrangeDarkMode,
    surface = RunsterDarkSurface,
    surfaceContainer = RunsterDarkGray,
    onBackground = Color.White,
    onSurface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    outlineVariant = RunsterDarkGray
)

private val LightColorScheme = lightColorScheme(
    primary = RunsterOrange,
    secondary = RunsterOrangeLight,
    tertiary = RunsterOrangeDark,
    background = RunsterBackground,
    surface = RunsterCream,
    surfaceContainer = Color.White,
    onSurface = Color.Black,
    outlineVariant = RunsterGray
)

//main theme wrapper, supports light/dark/auto modes
@Composable
fun RunsterTheme(
    themeMode: ThemeMode = ThemeMode.AUTOMATIC,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTOMATIC -> systemDarkTheme
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
