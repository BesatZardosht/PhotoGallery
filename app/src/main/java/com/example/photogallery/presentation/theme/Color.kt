package com.example.photogallery.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Purple brand palette
private val Purple10 = Color(0xFF1A0050)
private val Purple20 = Color(0xFF2D0079)
private val Purple40 = Color(0xFF5E35B1)
private val Purple80 = Color(0xFFCDB8FF)
private val Purple90 = Color(0xFFEDE7F6)

// Teal accent
private val Teal30 = Color(0xFF00504A)
private val Teal40 = Color(0xFF00796B)
private val Teal80 = Color(0xFF80CBC4)
private val Teal90 = Color(0xFFB2DFDB)

// Error
private val Red10 = Color(0xFF410002)
private val Red20 = Color(0xFF690005)
private val Red40 = Color(0xFFBA1A1A)
private val Red80 = Color(0xFFFFB4AB)
private val Red90 = Color(0xFFFFDAD6)

// Neutrals
private val Neutral10 = Color(0xFF1C1B1F)
private val Neutral20 = Color(0xFF313033)
private val Neutral90 = Color(0xFFE6E1E5)
private val Neutral95 = Color(0xFFF4EFF4)
private val Neutral99 = Color(0xFFFFFBFF)

private val NeutralVariant30 = Color(0xFF49454E)
private val NeutralVariant50 = Color(0xFF7A757F)
private val NeutralVariant60 = Color(0xFF948F99)
private val NeutralVariant80 = Color(0xFFCAC4CF)
private val NeutralVariant90 = Color(0xFFE7E0EB)

val LightColorScheme = lightColorScheme(
    primary = Purple40,
    onPrimary = Color.White,
    primaryContainer = Purple90,
    onPrimaryContainer = Purple10,
    secondary = Teal40,
    onSecondary = Color.White,
    secondaryContainer = Teal90,
    onSecondaryContainer = Teal30,
    error = Red40,
    onError = Color.White,
    errorContainer = Red90,
    onErrorContainer = Red10,
    background = Neutral99,
    onBackground = Neutral10,
    surface = Neutral99,
    onSurface = Neutral10,
    surfaceVariant = NeutralVariant90,
    onSurfaceVariant = NeutralVariant30,
    outline = NeutralVariant50,
    outlineVariant = NeutralVariant90,
    scrim = Color.Black,
    inverseSurface = Neutral20,
    inverseOnSurface = Neutral95,
    inversePrimary = Purple80,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8F2FD),
    surfaceContainer = Color(0xFFF0EAF5),
    surfaceContainerHigh = Color(0xFFEAE4EF),
    surfaceContainerHighest = Color(0xFFE4DEE9),
)

val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378A),
    onPrimaryContainer = Purple90,
    secondary = Teal80,
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF00504B),
    onSecondaryContainer = Color(0xFF9EF2EB),
    error = Red80,
    onError = Red20,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Red90,
    background = Color(0xFF141218),
    onBackground = Neutral90,
    surface = Color(0xFF141218),
    onSurface = Neutral90,
    surfaceVariant = NeutralVariant30,
    onSurfaceVariant = NeutralVariant80,
    outline = NeutralVariant60,
    outlineVariant = NeutralVariant30,
    scrim = Color.Black,
    inverseSurface = Neutral90,
    inverseOnSurface = Neutral20,
    inversePrimary = Purple40,
    surfaceContainerLowest = Color(0xFF0E0C13),
    surfaceContainerLow = Color(0xFF1C1B1F),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
)
