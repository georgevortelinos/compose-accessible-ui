package example.library.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Everything that a design direction decides, in one place. */
class Look(
    val light: ColorScheme,
    val dark: ColorScheme,
    val typography: Typography,
    val shapes: Shapes,
)

/**
 * The few colours that are really chosen. [action] is for what can be pressed, [field] is the one
 * large area that people remember.
 */
class Palette(
    val background: Color,
    val text: Color,
    val quietText: Color,
    val line: Color,
    val action: Color,
    val onAction: Color,
    val field: Color,
    val onField: Color,
    val error: Color,
    val onError: Color,
)

/**
 * All of Material's colour roles from one [Palette]. Roles that are left out would keep Material's
 * purple, and it then turns up in a menu or a dialog.
 */
fun Palette.toColorScheme(): ColorScheme {
    fun tint(amount: Float) = lerp(background, text, amount)
    val soft = action.copy(alpha = 0.12f).compositeOver(background)
    // Every role is set below, so it makes no difference that this starts from the light scheme.
    return lightColorScheme(
        primary = action,
        onPrimary = onAction,
        primaryContainer = field,
        onPrimaryContainer = onField,
        inversePrimary = lerp(action, background, 0.7f),
        secondary = action,
        onSecondary = onAction,
        secondaryContainer = soft,
        onSecondaryContainer = text,
        tertiary = action,
        onTertiary = onAction,
        tertiaryContainer = soft,
        onTertiaryContainer = text,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        surfaceVariant = tint(0.07f),
        onSurfaceVariant = quietText,
        surfaceTint = action,
        inverseSurface = text,
        inverseOnSurface = background,
        error = error,
        onError = onError,
        errorContainer = error.copy(alpha = 0.12f).compositeOver(background),
        onErrorContainer = text,
        outline = line,
        outlineVariant = lerp(background, line, 0.4f),
        scrim = Color.Black,
        surfaceBright = background,
        surfaceDim = tint(0.12f),
        surfaceContainerLowest = background,
        surfaceContainerLow = tint(0.02f),
        surfaceContainer = tint(0.04f),
        surfaceContainerHigh = tint(0.06f),
        surfaceContainerHighest = tint(0.08f),
    )
}

/**
 * Few steps, clearly different from each other. [titles] is the typeface of titles only: body text
 * stays in the phone's own font, which is the easiest to read and has every language.
 */
fun typography(
    display: TextUnit,
    headline: TextUnit,
    title: TextUnit,
    weight: FontWeight,
    titles: FontFamily = FontFamily.Default,
): Typography {
    // Line height in em follows the font size, also when WholeWords makes the font smaller.
    fun style(size: TextUnit, weight: FontWeight, lineHeight: TextUnit, family: FontFamily = FontFamily.Default) =
        TextStyle(fontSize = size, fontWeight = weight, lineHeight = lineHeight, fontFamily = family)
    val quiet = style(16.sp, FontWeight.Normal, 1.4.em)
    return Typography(
        displayLarge = style(display, weight, 1.0.em, titles),
        headlineLarge = style(headline, weight, 1.1.em, titles),
        titleLarge = style(title, weight, 1.25.em, titles),
        bodyLarge = style(18.sp, FontWeight.Normal, 1.45.em),
        labelLarge = style(18.sp, FontWeight.SemiBold, 1.25.em),
        bodyMedium = quiet,
        // Material blends this one with bodyLarge for the label of a text field. Blending em with
        // the default's sp crashes, so both need the same unit.
        bodySmall = quiet,
    )
}

/** One corner size for everything that can be pressed. */
fun corners(size: Dp) = RoundedCornerShape(size).let {
    Shapes(extraSmall = it, small = it, medium = it, large = it, extraLarge = it)
}
