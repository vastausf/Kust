package com.vastausf.kust.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class Colors(
    val primary: Color,
    val accent: Color,
    val background: Color,
    val surface: Color,
    val textAndIcons: Color,
    val textAndIconsSecondary: Color,
    val outline: Color,
)

val LocalColors = staticCompositionLocalOf {
    Colors(
        primary = Color.Unspecified,
        accent = Color.Unspecified,
        background = Color.Unspecified,
        surface = Color.Unspecified,
        textAndIcons = Color.Unspecified,
        textAndIconsSecondary = Color.Unspecified,
        outline = Color.Unspecified,
    )
}

val LightColors = Colors(
    primary = Color(0xFF3D2B1F),
    accent = Color(0xFFB5651D),
    background = Color(0xFFFCFAF9),
    surface = Color(0xFFF6F2F0),
    textAndIcons = Color(0xFF3D2B1F),
    textAndIconsSecondary = Color(0xFF96817E),
    outline = Color(0xFFF6ECE7),
)

val DarkColors = Colors(
    primary = Color(0xFFE8C99A),
    accent = Color(0xFFFFB74D),
    background = Color(0xFF110E07),
    surface = Color(0xFF130F09),
    textAndIcons = Color(0xFFF5DFC5),
    textAndIconsSecondary = Color(0xFFC0AEAE),
    outline = Color(0xFFDEB3A3),
)
