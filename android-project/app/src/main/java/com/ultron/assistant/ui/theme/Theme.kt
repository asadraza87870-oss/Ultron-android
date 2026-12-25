package com.ultron.assistant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class UltronPalette(
    val background: Color,
    val foreground: Color,
    val secondary: Color,
    val hairline: Color,
    val inverseBackground: Color,
    val inverseForeground: Color,
    val isDark: Boolean
)

val LocalUltronPalette = staticCompositionLocalOf {
    UltronPalette(
        background = PureBlack,
        foreground = PureWhite,
        secondary = MidGray,
        hairline = DarkHairline,
        inverseBackground = PureWhite,
        inverseForeground = PureBlack,
        isDark = true
    )
}

private val UltronDarkScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = PureBlack,
    onSurface = PureWhite,
    surfaceVariant = PureBlack,
    onSurfaceVariant = MidGray,
    outline = DarkHairline
)

private val UltronLightScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = PureWhite,
    onSurfaceVariant = MidGray,
    outline = LightHairline
)

@Composable
fun UltronTheme(
    darkTheme: Boolean = true,
    ultraDim: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) {
        UltronPalette(
            background = PureBlack,
            foreground = if (ultraDim) MidGray else PureWhite,
            secondary = if (ultraDim) DimWhite else MidGray,
            hairline = DarkHairline,
            inverseBackground = if (ultraDim) MidGray else PureWhite,
            inverseForeground = PureBlack,
            isDark = true
        )
    } else {
        UltronPalette(
            background = PureWhite,
            foreground = PureBlack,
            secondary = MidGray,
            hairline = LightHairline,
            inverseBackground = PureBlack,
            inverseForeground = PureWhite,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalUltronPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) UltronDarkScheme else UltronLightScheme,
            typography = UltronTypography,
            content = content
        )
    }
}
