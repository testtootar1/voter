package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VoterAccent,
    secondary = VoterNavyLight,
    background = VoterBgDark,
    surface = VoterSurfDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = VoterTextDark,
    onSurface = VoterTextDark,
    primaryContainer = VoterSurfDark2,
    onPrimaryContainer = VoterTextDark,
    secondaryContainer = VoterNavyDark,
    onSecondaryContainer = VoterTextDarkSecondary,
    outline = VoterDividerDark
)

private val LightColorScheme = lightColorScheme(
    primary = VoterNavy,
    secondary = VoterNavyLight,
    background = VoterBgLight,
    surface = VoterSurfLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = VoterTextLight,
    onSurface = VoterTextLight,
    primaryContainer = VoterAccentLight, // EADDFF soft lavender
    onPrimaryContainer = VoterNavyDark,   // 21005D deep purple
    secondaryContainer = Color(0xFFECE6F0), // ECE6F0 search / neutral container
    onSecondaryContainer = VoterTextLightSecondary, // 49454F muted purple-grey
    outline = VoterDividerLight // CAC4D0 border color
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
