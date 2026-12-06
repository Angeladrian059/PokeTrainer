package com.example.poketrainer.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val LightColors = lightColorScheme(
    primary = Color(0xFFC62828), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD5), onPrimaryContainer = Color(0xFF410001),
    secondary = Color(0xFF1E3A8A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE1FF), onSecondaryContainer = Color(0xFF001550),
    tertiary = Color(0xFF7A5900), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE08A), onTertiaryContainer = Color(0xFF261A00),
    background = Color(0xFFFFF8F7), onBackground = Color(0xFF231918),
    surface = Color(0xFFFFF8F7), onSurface = Color(0xFF231918),
    surfaceVariant = Color(0xFFF5DDDA), onSurfaceVariant = Color(0xFF534341),
    surfaceContainerLow = Color(0xFFFCF1EF), surfaceContainer = Color(0xFFF7EBE9),
    surfaceContainerHigh = Color(0xFFF1E5E3),
    outline = Color(0xFF857371), outlineVariant = Color(0xFFD8C2BF),
    error = Color(0xFFB3261E), onError = Color.White,
    errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4AB), onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF93000A), onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFB6C4FF), onSecondary = Color(0xFF002A78),
    secondaryContainer = Color(0xFF2D4491), onSecondaryContainer = Color(0xFFDCE1FF),
    tertiary = Color(0xFFF2C04D), onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = Color(0xFF5A4300), onTertiaryContainer = Color(0xFFFFE08A),
    background = Color(0xFF1A1110), onBackground = Color(0xFFF1DEDC),
    surface = Color(0xFF1A1110), onSurface = Color(0xFFF1DEDC),
    surfaceVariant = Color(0xFF534341), onSurfaceVariant = Color(0xFFD8C2BF),
    surfaceContainerLow = Color(0xFF231918), surfaceContainer = Color(0xFF271D1C),
    surfaceContainerHigh = Color(0xFF322826),
    outline = Color(0xFFA08C8A), outlineVariant = Color(0xFF534341),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
)
