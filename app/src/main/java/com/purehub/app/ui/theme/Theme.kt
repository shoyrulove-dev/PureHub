package com.purehub.app.ui.theme

import android.app.Activity
import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFF7C3AED),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE3FF),
    onPrimaryContainer = Color(0xFF3B1675),
    secondary = Color(0xFF8B5CF6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEFF),
    onSecondaryContainer = Color(0xFF32105F),
    tertiary = Color(0xFFA970FF),
    background = Color(0xFFEEE7FF),
    surface = Color(0xFFFAF7FF),
    surfaceContainerLowest = Color(0xFFFAF7FF),
    surfaceContainerLow = Color(0xFFF3EDFF),
    surfaceContainer = Color(0xFFEFE7FC),
    surfaceContainerHigh = Color(0xFFE9DFF9),
    surfaceContainerHighest = Color(0xFFE2D5F3),
    outline = Color(0xFF796B8D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA970FF),
    onPrimary = Color(0xFF24103F),
    primaryContainer = Color(0xFF4C1D95),
    onPrimaryContainer = Color(0xFFEDE3FF),
    secondary = Color(0xFFC4B5FD),
    onSecondary = Color(0xFF2E1065),
    secondaryContainer = Color(0xFF3A2461),
    onSecondaryContainer = Color(0xFFF1E8FF),
    tertiary = Color(0xFFE9D5FF),
    background = Color(0xFF17112B),
    surface = Color(0xFF211936),
    surfaceContainerLowest = Color(0xFF191229),
    surfaceContainerLow = Color(0xFF251C37),
    surfaceContainer = Color(0xFF2B2140),
    surfaceContainerHigh = Color(0xFF34294A),
    surfaceContainerHighest = Color(0xFF403454),
    outline = Color(0xFFA8A0BC),
)

private val PureHubShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
@Suppress("DEPRECATION")
@SuppressLint("NewApi")
fun PureHubTheme(
    // Keep the product palette consistent across devices. Following the system
    // theme made the same build violet/black on one phone and nearly white on
    // another, which also changed the contrast of every mini-app surface.
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PureHubShapes,
        content = content,
    )
}
