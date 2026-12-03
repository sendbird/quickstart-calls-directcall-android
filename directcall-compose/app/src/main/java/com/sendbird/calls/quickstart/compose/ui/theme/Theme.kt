package com.sendbird.calls.quickstart.compose.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp

// The colors of the directcall-kotlin sample (res/values/colors.xml and its layouts).
val ColorPrimary = Color(0xFF774DF2)
val ColorPrimaryDark = Color(0xFF512DA8)
val ColorAccent = Color(0xFF1FCC94)
val AppBackground = Color(0xFFFFFFFF)
val CallBackground = Color(0xFF2C2C2C)
val ColorExcellent = Color(0xFF019C6E)
val ColorAverage = Color(0xFFFFC233)
val ColorPoor = Color(0xFFD9352C)

/** The purple of the sign-in buttons. */
val ButtonPurple = Color(0xFF7B53EF)
val ButtonPurplePressed = Color(0xFF4D2AA6)
val ButtonPurpleLight = Color(0xFFE2DFFF)
val DisabledBackground = Color(0xFFF0F0F0)

/** Black text with the alpha values used by the sample: #e1000000, #80000000, #61000000, #1e000000. */
val TextPrimary = Color(0xE1000000)
val TextSecondary = Color(0x80000000)
val TextHint = Color(0x61000000)
val DividerColor = Color(0x1E000000)
val TextOnCall = Color(0xE1FFFFFF)

private val LightColors = lightColorScheme(
    primary = ColorPrimary,
    onPrimary = Color.White,
    secondary = ColorAccent,
    background = AppBackground,
    surface = AppBackground,
)

/**
 * Text that is laid out like a `TextView`: 14sp with no extra letter spacing or line height,
 * with the font padding and the same line breaking, so that texts take the same space as in directcall-kotlin.
 */
private val ViewTextStyle = TextStyle(
    fontSize = 14.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineBreak = LineBreak.Paragraph,
)

/** The sample has a light UI only, like the directcall-kotlin sample. */
@Composable
fun SendbirdCallsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors) {
        CompositionLocalProvider(LocalTextStyle provides ViewTextStyle, content = content)
    }
}
