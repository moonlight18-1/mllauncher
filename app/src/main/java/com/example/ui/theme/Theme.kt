package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.model.AccentTheme

private fun buildDarkScheme(accent: AccentTheme): ColorScheme {
    val (primary, secondary, container) = when (accent) {
        AccentTheme.CYAN -> Triple(CyanPrimary, CyanSecondary, CyanContainer)
        AccentTheme.EMERALD -> Triple(EmeraldPrimary, EmeraldSecondary, EmeraldContainer)
        AccentTheme.AMBER -> Triple(AmberPrimary, AmberSecondary, AmberContainer)
        AccentTheme.VIOLET -> Triple(VioletPrimary, VioletSecondary, VioletContainer)
        AccentTheme.DYNAMIC -> Triple(CyanPrimary, CyanSecondary, CyanContainer)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = ObsidianBase,
        primaryContainer = container,
        onPrimaryContainer = ObsidianOnSurface,
        secondary = secondary,
        onSecondary = ObsidianBase,
        background = ObsidianBase,
        onBackground = ObsidianOnSurface,
        surface = ObsidianSurface,
        onSurface = ObsidianOnSurface,
        surfaceVariant = ObsidianSurfaceElevated,
        onSurfaceVariant = ObsidianOnSurfaceMuted,
        outline = ObsidianBorder,
        outlineVariant = ObsidianBorder.copy(alpha = 0.5f),
        error = ErrorRed,
        onError = ObsidianBase
    )
}

private fun buildLightScheme(accent: AccentTheme): ColorScheme {
    val (primary, secondary, container) = when (accent) {
        AccentTheme.CYAN -> Triple(Color(0xFF0284C7), Color(0xFF0D9488), Color(0xFFE0F2FE))
        AccentTheme.EMERALD -> Triple(Color(0xFF059669), Color(0xFF10B981), Color(0xFFD1FAE5))
        AccentTheme.AMBER -> Triple(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFEF3C7))
        AccentTheme.VIOLET -> Triple(Color(0xFF7C3AED), Color(0xFF8B5CF6), Color(0xFFEDE9FE))
        AccentTheme.DYNAMIC -> Triple(Color(0xFF0284C7), Color(0xFF0D9488), Color(0xFFE0F2FE))
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = container,
        onPrimaryContainer = StudioLightOnSurface,
        secondary = secondary,
        onSecondary = Color.White,
        background = StudioLightBase,
        onBackground = StudioLightOnSurface,
        surface = StudioLightSurface,
        onSurface = StudioLightOnSurface,
        surfaceVariant = StudioLightSurfaceElevated,
        onSurfaceVariant = StudioLightOnSurfaceMuted,
        outline = StudioLightBorder,
        outlineVariant = StudioLightBorder.copy(alpha = 0.6f),
        error = Color(0xFFDC2626),
        onError = Color.White
    )
}

@Composable
fun MLLauncherTheme(
    darkTheme: Boolean = true,
    accentTheme: AccentTheme = AccentTheme.CYAN,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        accentTheme == AccentTheme.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> buildDarkScheme(accentTheme)
        else -> buildLightScheme(accentTheme)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LauncherTypography,
        content = content
    )
}
