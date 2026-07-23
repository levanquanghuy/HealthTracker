package com.fpt.healthtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.fpt.healthtracker.feature.settings.domain.model.ColorPalette
import com.fpt.healthtracker.feature.settings.domain.model.ThemeMode

@Composable
fun HealthTrackerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    colorPalette: ColorPalette = ColorPalette.GREEN,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) {
        createDarkColorScheme(colorPalette)
    } else {
        createLightColorScheme(colorPalette)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

fun ColorPalette.previewColor(): Color =
    paletteTokens(this, darkTheme = false).primary

private fun createLightColorScheme(
    palette: ColorPalette
) = paletteTokens(palette, darkTheme = false).let { colors ->
    lightColorScheme(
        primary = colors.primary,
        onPrimary = colors.onPrimary,
        primaryContainer = colors.primaryContainer,
        onPrimaryContainer = colors.onPrimaryContainer,
        secondary = colors.secondary,
        onSecondary = colors.onSecondary,
        secondaryContainer = colors.secondaryContainer,
        onSecondaryContainer = colors.onSecondaryContainer,
        tertiary = colors.secondary,
        onTertiary = colors.onSecondary,
        tertiaryContainer = colors.secondaryContainer,
        onTertiaryContainer = colors.onSecondaryContainer,
        background = Color(0xFFFAFDFB),
        onBackground = Color(0xFF191C1B),
        surface = Color(0xFFFAFDFB),
        onSurface = Color(0xFF191C1B),
        surfaceVariant = Color(0xFFDBE5E1),
        onSurfaceVariant = Color(0xFF3F4946),
        outline = Color(0xFF6F7976),
        outlineVariant = Color(0xFFBFC9C5),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFF2E3130),
        inverseOnSurface = Color(0xFFF0F1EF),
        inversePrimary = colors.primaryContainer,
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        surfaceTint = colors.primary,
        surfaceDim = Color(0xFFDADBD9),
        surfaceBright = Color(0xFFFAFDFB),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF4F7F5),
        surfaceContainer = Color(0xFFEEF1EF),
        surfaceContainerHigh = Color(0xFFE8EBE9),
        surfaceContainerHighest = Color(0xFFE2E5E3)
    )
}

private fun createDarkColorScheme(
    palette: ColorPalette
) = paletteTokens(palette, darkTheme = true).let { colors ->
    darkColorScheme(
        primary = colors.primary,
        onPrimary = colors.onPrimary,
        primaryContainer = colors.primaryContainer,
        onPrimaryContainer = colors.onPrimaryContainer,
        secondary = colors.secondary,
        onSecondary = colors.onSecondary,
        secondaryContainer = colors.secondaryContainer,
        onSecondaryContainer = colors.onSecondaryContainer,
        tertiary = colors.secondary,
        onTertiary = colors.onSecondary,
        tertiaryContainer = colors.secondaryContainer,
        onTertiaryContainer = colors.onSecondaryContainer,
        background = Color(0xFF101413),
        onBackground = Color(0xFFE1E3E1),
        surface = Color(0xFF101413),
        onSurface = Color(0xFFE1E3E1),
        surfaceVariant = Color(0xFF3F4946),
        onSurfaceVariant = Color(0xFFBFC9C5),
        outline = Color(0xFF89938F),
        outlineVariant = Color(0xFF3F4946),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFFE1E3E1),
        inverseOnSurface = Color(0xFF2E3130),
        inversePrimary = colors.primaryContainer,
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        surfaceTint = colors.primary,
        surfaceDim = Color(0xFF101413),
        surfaceBright = Color(0xFF363A38),
        surfaceContainerLowest = Color(0xFF0B0F0E),
        surfaceContainerLow = Color(0xFF191C1B),
        surfaceContainer = Color(0xFF1D201F),
        surfaceContainerHigh = Color(0xFF272B29),
        surfaceContainerHighest = Color(0xFF323634)
    )
}

private fun paletteTokens(
    palette: ColorPalette,
    darkTheme: Boolean
): PaletteTokens {
    if (darkTheme) {
        return when (palette) {
            ColorPalette.GREEN -> PaletteTokens(
                primary = Color(0xFF5EE0C2),
                onPrimary = Color(0xFF00382F),
                primaryContainer = Color(0xFF005047),
                onPrimaryContainer = Color(0xFF7FF8DD),
                secondary = Color(0xFFB1CCC4),
                onSecondary = Color(0xFF1D352F),
                secondaryContainer = Color(0xFF344C46),
                onSecondaryContainer = Color(0xFFCCE8E0)
            )
            ColorPalette.BLUE -> PaletteTokens(
                primary = Color(0xFFA4C9FF),
                onPrimary = Color(0xFF00315B),
                primaryContainer = Color(0xFF004881),
                onPrimaryContainer = Color(0xFFD3E4FF),
                secondary = Color(0xFFBBC7DB),
                onSecondary = Color(0xFF253140),
                secondaryContainer = Color(0xFF3B4858),
                onSecondaryContainer = Color(0xFFD7E3F7)
            )
            ColorPalette.PURPLE -> PaletteTokens(
                primary = Color(0xFFD0BCFF),
                onPrimary = Color(0xFF381E72),
                primaryContainer = Color(0xFF4F378B),
                onPrimaryContainer = Color(0xFFEADDFF),
                secondary = Color(0xFFCCC2DC),
                onSecondary = Color(0xFF332D41),
                secondaryContainer = Color(0xFF4A4458),
                onSecondaryContainer = Color(0xFFE8DEF8)
            )
            ColorPalette.ORANGE -> PaletteTokens(
                primary = Color(0xFFFFB77D),
                onPrimary = Color(0xFF522300),
                primaryContainer = Color(0xFF743500),
                onPrimaryContainer = Color(0xFFFFDBC4),
                secondary = Color(0xFFE3C1A7),
                onSecondary = Color(0xFF412B1A),
                secondaryContainer = Color(0xFF5A412F),
                onSecondaryContainer = Color(0xFFFFDBC4)
            )
        }
    }

    return when (palette) {
        ColorPalette.GREEN -> PaletteTokens(
            primary = Color(0xFF006B5F),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF7FF8DD),
            onPrimaryContainer = Color(0xFF00201C),
            secondary = Color(0xFF4A635D),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFCCE8E0),
            onSecondaryContainer = Color(0xFF06201B)
        )
        ColorPalette.BLUE -> PaletteTokens(
            primary = Color(0xFF1769AA),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD3E4FF),
            onPrimaryContainer = Color(0xFF001C38),
            secondary = Color(0xFF535F70),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD7E3F7),
            onSecondaryContainer = Color(0xFF101C2B)
        )
        ColorPalette.PURPLE -> PaletteTokens(
            primary = Color(0xFF6750A4),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFEADDFF),
            onPrimaryContainer = Color(0xFF21005D),
            secondary = Color(0xFF625B71),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE8DEF8),
            onSecondaryContainer = Color(0xFF1D192B)
        )
        ColorPalette.ORANGE -> PaletteTokens(
            primary = Color(0xFF9A4600),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFDBC4),
            onPrimaryContainer = Color(0xFF321300),
            secondary = Color(0xFF765844),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFFFDBC4),
            onSecondaryContainer = Color(0xFF2B1708)
        )
    }
}

private data class PaletteTokens(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color
)
