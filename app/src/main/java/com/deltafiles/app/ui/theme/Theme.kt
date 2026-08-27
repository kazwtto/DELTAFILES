package com.deltafiles.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val PixelShapes = Shapes(
    extraSmall = RoundedCornerShape(1.dp),
    small = RoundedCornerShape(1.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(2.dp)
)

@Composable
fun TennaTheme(
    accentName: String = "yellow",
    themeName: String = "tenna",
    content: @Composable () -> Unit
) {
    val accent = accentColor(accentName)
    val systemDark = isSystemInDarkTheme()
    val scheme = when (themeName) {
        "system" -> if (systemDark) standardDarkScheme(accent) else standardLightScheme(accent)
        "light" -> standardLightScheme(accent)
        "dark" -> standardDarkScheme(accent)
        "dracula" -> draculaScheme(accent)
        "cappuccino" -> cappuccinoScheme(accent)
        "espresso" -> espressoScheme(accent)
        "amoled" -> amoledScheme(accent)
        else -> tennaScheme(accent)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = scheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                scheme.surface.luminance() > 0.5f
        }
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = TennaTypography,
        shapes = PixelShapes,
        content = content
    )
}

private fun tennaScheme(accent: Color): ColorScheme = darkColorScheme(
    primary = accent,
    secondary = TennaPink,
    tertiary = Color(0xFF70D7FF),
    background = TennaBg,
    surface = TennaSurface1,
    surfaceVariant = TennaSurface2,
    onPrimary = TennaBg,
    onSecondary = Color.White,
    onBackground = TennaTextPrimary,
    onSurface = TennaTextPrimary,
    onSurfaceVariant = TennaTextSecondary,
    outline = TennaOutline,
    outlineVariant = TennaOutline
)

private fun standardLightScheme(accent: Color): ColorScheme = lightColorScheme(
    primary = accent,
    secondary = Color(0xFFB92B68),
    tertiary = Color(0xFF237C99),
    background = Color(0xFFF4F4F7),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8E8EE),
    onPrimary = Color(0xFF171717),
    onSecondary = Color.White,
    onBackground = Color(0xFF19191E),
    onSurface = Color(0xFF19191E),
    onSurfaceVariant = Color(0xFF5C5C67),
    outline = Color(0xFFB8B8C2),
    outlineVariant = Color(0xFFD2D2DA)
)

private fun standardDarkScheme(accent: Color): ColorScheme = darkColorScheme(
    primary = accent,
    secondary = Color(0xFFF06A9F),
    tertiary = Color(0xFF67C9E8),
    background = Color(0xFF121217),
    surface = Color(0xFF1A1A20),
    surfaceVariant = Color(0xFF25252D),
    onPrimary = Color(0xFF151515),
    onSecondary = Color(0xFF171217),
    onBackground = Color(0xFFF2F2F4),
    onSurface = Color(0xFFF2F2F4),
    onSurfaceVariant = Color(0xFFB6B6C0),
    outline = Color(0xFF454550),
    outlineVariant = Color(0xFF35353E)
)

private fun draculaScheme(accent: Color): ColorScheme = darkColorScheme(
    primary = accent,
    secondary = Color(0xFFFF79C6),
    tertiary = Color(0xFF8BE9FD),
    background = Color(0xFF282A36),
    surface = Color(0xFF30323E),
    surfaceVariant = Color(0xFF44475A),
    onPrimary = Color(0xFF181820),
    onSecondary = Color(0xFF282A36),
    onBackground = Color(0xFFF8F8F2),
    onSurface = Color(0xFFF8F8F2),
    onSurfaceVariant = Color(0xFFBFBFC7),
    outline = Color(0xFF6272A4),
    outlineVariant = Color(0xFF44475A)
)

private fun cappuccinoScheme(accent: Color): ColorScheme = lightColorScheme(
    primary = accent,
    secondary = Color(0xFFC9869B),
    tertiary = Color(0xFF7FAE9A),
    background = Color(0xFFF4E8D8),
    surface = Color(0xFFFFF8EF),
    surfaceVariant = Color(0xFFEAD8C5),
    onPrimary = Color(0xFF342B25),
    onSecondary = Color(0xFF34252A),
    onBackground = Color(0xFF493B33),
    onSurface = Color(0xFF493B33),
    onSurfaceVariant = Color(0xFF75645A),
    outline = Color(0xFFC7AE98),
    outlineVariant = Color(0xFFDDC8B4)
)

private fun espressoScheme(accent: Color): ColorScheme = darkColorScheme(
    primary = accent,
    secondary = Color(0xFFD3A092),
    tertiary = Color(0xFFA8B99E),
    background = Color(0xFF211C1A),
    surface = Color(0xFF2C2522),
    surfaceVariant = Color(0xFF3A302C),
    onPrimary = Color(0xFF211C1A),
    onSecondary = Color(0xFF211C1A),
    onBackground = Color(0xFFF1E4D9),
    onSurface = Color(0xFFF1E4D9),
    onSurfaceVariant = Color(0xFFCBB8AA),
    outline = Color(0xFF645249),
    outlineVariant = Color(0xFF4A3D37)
)


private fun amoledScheme(accent: Color): ColorScheme = darkColorScheme(
    primary = accent,
    secondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFB8B8B8),
    background = Color.Black,
    surface = Color.Black,
    surfaceVariant = Color(0xFF0A0A0A),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFBEBEBE),
    outline = Color(0xFF303030),
    outlineVariant = Color(0xFF1A1A1A)
)
