package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.ReadingTheme

val LocalHandbookColors = staticCompositionLocalOf { LightHandbookColors }

private val LightM3Scheme = lightColorScheme(
    primary = SignalCrimson,
    onPrimary = LightHeaderText,
    primaryContainer = LightAlertBg,
    onPrimaryContainer = LightAlertText,
    secondary = LightInfoBorder,
    onSecondary = LightHeaderText,
    secondaryContainer = LightInfoBg,
    onSecondaryContainer = LightInfoText,
    tertiary = LightWarningBorder,
    onTertiary = LightHeaderText,
    tertiaryContainer = LightWarningBg,
    onTertiaryContainer = LightWarningText,
    background = LightBgBody,
    onBackground = LightTextMain,
    surface = LightBgCard,
    onSurface = LightTextMain,
    surfaceVariant = LightBgSubtle,
    onSurfaceVariant = LightTextMuted,
    outline = LightBorder,
    outlineVariant = LightBorderSubtle,
)

private val SepiaM3Scheme = lightColorScheme(
    primary = SepiaAlertBorder,
    onPrimary = SepiaHeaderText,
    primaryContainer = SepiaAlertBg,
    onPrimaryContainer = SepiaAlertText,
    secondary = LightInfoBorder,
    onSecondary = SepiaHeaderText,
    secondaryContainer = LightInfoBg,
    onSecondaryContainer = LightInfoText,
    tertiary = LightWarningBorder,
    onTertiary = SepiaHeaderText,
    tertiaryContainer = LightWarningBg,
    onTertiaryContainer = LightWarningText,
    background = SepiaBgBody,
    onBackground = SepiaTextMain,
    surface = SepiaBgCard,
    onSurface = SepiaTextMain,
    surfaceVariant = SepiaBgSubtle,
    onSurfaceVariant = SepiaTextMuted,
    outline = SepiaBorder,
    outlineVariant = SepiaBorderSubtle,
)

private val DarkM3Scheme = darkColorScheme(
    primary = SignalCrimsonLight,
    onPrimary = DarkHeaderText,
    primaryContainer = DarkAlertBg,
    onPrimaryContainer = DarkAlertText,
    secondary = DarkInfoBorder,
    onSecondary = DarkHeaderText,
    secondaryContainer = DarkInfoBg,
    onSecondaryContainer = DarkInfoText,
    tertiary = DarkWarningBorder,
    onTertiary = DarkHeaderBg,
    tertiaryContainer = DarkWarningBg,
    onTertiaryContainer = DarkWarningText,
    background = DarkBgBody,
    onBackground = DarkTextMain,
    surface = DarkBgCard,
    onSurface = DarkTextMain,
    surfaceVariant = DarkBgSubtle,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorderSubtle,
)

@Composable
fun DutyOfficerTheme(
    readingTheme: ReadingTheme = ReadingTheme.LIGHT,
    content: @Composable () -> Unit,
) {
    val handbookColors = when (readingTheme) {
        ReadingTheme.LIGHT -> LightHandbookColors
        ReadingTheme.SEPIA -> SepiaHandbookColors
        ReadingTheme.DARK -> DarkHandbookColors
    }

    val colorScheme = when (readingTheme) {
        ReadingTheme.LIGHT -> LightM3Scheme
        ReadingTheme.SEPIA -> SepiaM3Scheme
        ReadingTheme.DARK -> DarkM3Scheme
    }

    CompositionLocalProvider(LocalHandbookColors provides handbookColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DutyOfficerTypography,
            content = content,
        )
    }
}
