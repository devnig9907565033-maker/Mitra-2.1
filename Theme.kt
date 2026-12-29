package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class RoomMitraExtendedColors(
    val headerStart: Color,
    val headerEnd: Color,
    val cardAccentBorder: Color,
    val priceBadgeBg: Color,
    val priceBadgeText: Color,
    val callButtonBg: Color,
    val callButtonText: Color,
    val tagBg: Color,
    val tagText: Color,
    val mitraNoteBg: Color,
    val mitraNoteBorder: Color,
    val mitraNoteText: Color,
    val mitraNoteIcon: Color,
    val goldBannerStart: Color,
    val goldBannerEnd: Color,
    val goldBannerText: Color,
    val chatOwnerBg: Color,
    val chatOwnerText: Color,
    val chatUserBg: Color,
    val chatUserText: Color,
    val subtleBorder: Color,
    val textMuted: Color,
    val favoriteTint: Color,
    val dangerBg: Color,
    val dangerText: Color
)

private val LightExtendedColors = RoomMitraExtendedColors(
    headerStart = RoyalBlue600,
    headerEnd = Teal700,
    cardAccentBorder = RoyalBlue600,
    priceBadgeBg = Teal50,
    priceBadgeText = Teal700,
    callButtonBg = Teal600,
    callButtonText = Color.White,
    tagBg = RoyalBlue50,
    tagText = RoyalBlue600,
    mitraNoteBg = Gold50,
    mitraNoteBorder = Gold500,
    mitraNoteText = Gold900,
    mitraNoteIcon = Gold600,
    goldBannerStart = Gold500,
    goldBannerEnd = Gold600,
    goldBannerText = Color(0xFF3E1F00),
    chatOwnerBg = RoyalBlue100,
    chatOwnerText = RoyalBlue700,
    chatUserBg = Teal100,
    chatUserText = Teal700,
    subtleBorder = LightBorder,
    textMuted = LightTextMuted,
    favoriteTint = Rose500,
    dangerBg = Rose50,
    dangerText = Rose500
)

private val DarkExtendedColors = RoomMitraExtendedColors(
    headerStart = RoyalBlue700,
    headerEnd = Teal700,
    cardAccentBorder = RoyalBlue300,
    priceBadgeBg = Color(0xFF0A2E2B),
    priceBadgeText = Teal400,
    callButtonBg = Teal600,
    callButtonText = Color.White,
    tagBg = Color(0xFF1A294B),
    tagText = RoyalBlue300,
    mitraNoteBg = GoldDarkSurface,
    mitraNoteBorder = GoldDarkBorder,
    mitraNoteText = GoldDarkText,
    mitraNoteIcon = Gold500,
    goldBannerStart = Gold600,
    goldBannerEnd = Gold700,
    goldBannerText = Color(0xFFFFFBEB),
    chatOwnerBg = Color(0xFF1E325C),
    chatOwnerText = RoyalBlue100,
    chatUserBg = Color(0xFF0E3B37),
    chatUserText = Teal100,
    subtleBorder = DarkBorder,
    textMuted = DarkTextMuted,
    favoriteTint = Color(0xFFF87171),
    dangerBg = RoseDarkBg,
    dangerText = Color(0xFFF87171)
)

val LocalRoomMitraColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue600,
    onPrimary = Color.White,
    primaryContainer = RoyalBlue50,
    onPrimaryContainer = RoyalBlue700,
    secondary = Teal600,
    onSecondary = Color.White,
    secondaryContainer = Teal50,
    onSecondaryContainer = Teal700,
    tertiary = Gold500,
    onTertiary = Color.White,
    tertiaryContainer = Gold50,
    onTertiaryContainer = Gold900,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurfaceContainer,
    surfaceContainer = LightBackground
)

private val DarkColorScheme = darkColorScheme(
    primary = RoyalBlue300,
    onPrimary = RoyalBlue700,
    primaryContainer = Color(0xFF1A294B),
    onPrimaryContainer = RoyalBlue100,
    secondary = Teal400,
    onSecondary = Color(0xFF042F2B),
    secondaryContainer = Color(0xFF0A2E2B),
    onSecondaryContainer = Teal100,
    tertiary = Gold500,
    onTertiary = Color(0xFF3E2200),
    tertiaryContainer = GoldDarkSurface,
    onTertiaryContainer = GoldDarkText,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurfaceContainer,
    surfaceContainer = DarkSurface
)

val RoomMitraShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object RoomMitraThemeDefaults {
    val colors: RoomMitraExtendedColors
        @Composable get() = LocalRoomMitraColors.current
}

@Composable
fun RoomMitraTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalRoomMitraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RoomMitraTypography,
            shapes = RoomMitraShapes,
            content = content
        )
    }
}
