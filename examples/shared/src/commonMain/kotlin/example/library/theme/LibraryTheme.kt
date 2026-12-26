package example.library.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Direction: "library poster". One flat marigold field per screen, ink-blue type, square corners.

private val Ink = Color(0xFF14213D)
private val Cobalt = Color(0xFF1B3FA8)
private val Marigold = Color(0xFFFFB81C)
private val Night = Color(0xFF0E1526)

// Roles left out keep Material's default purple tints, so all that its components may use are here.
val LightColors = lightColorScheme(
    primary = Cobalt,
    onPrimary = Color.White,
    primaryContainer = Marigold,
    onPrimaryContainer = Ink,
    background = Color.White,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    onSurfaceVariant = Color(0xFF47526B),
    secondary = Cobalt,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E8F7),
    onSecondaryContainer = Ink,
    tertiary = Cobalt,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE3E8F7),
    onTertiaryContainer = Ink,
    surfaceVariant = Color(0xFFEDF0F7),
    surfaceTint = Cobalt,
    surfaceDim = Color(0xFFD9DEEA),
    surfaceBright = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F8FC),
    surfaceContainer = Color(0xFFF2F4FA),
    surfaceContainerHigh = Color(0xFFEDF0F7),
    surfaceContainerHighest = Color(0xFFE6EAF4),
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFFB3C5FF),
    outline = Color(0xFF6B7690),
    outlineVariant = Color(0xFFC5CBDA),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFB3C5FF),
    onPrimary = Night,
    primaryContainer = Marigold,
    onPrimaryContainer = Ink,
    background = Night,
    onBackground = Color(0xFFF1F3F9),
    surface = Night,
    onSurface = Color(0xFFF1F3F9),
    onSurfaceVariant = Color(0xFFC0C8DA),
    secondary = Color(0xFFB3C5FF),
    onSecondary = Night,
    secondaryContainer = Color(0xFF2A3656),
    onSecondaryContainer = Color(0xFFF1F3F9),
    tertiary = Color(0xFFB3C5FF),
    onTertiary = Night,
    tertiaryContainer = Color(0xFF2A3656),
    onTertiaryContainer = Color(0xFFF1F3F9),
    surfaceVariant = Color(0xFF222C45),
    surfaceTint = Color(0xFFB3C5FF),
    surfaceDim = Night,
    surfaceBright = Color(0xFF2F3A58),
    surfaceContainerLowest = Color(0xFF0A101D),
    surfaceContainerLow = Color(0xFF141C30),
    surfaceContainer = Color(0xFF19223A),
    surfaceContainerHigh = Color(0xFF222C45),
    surfaceContainerHighest = Color(0xFF2A3656),
    inverseSurface = Color(0xFFF1F3F9),
    inverseOnSurface = Ink,
    inversePrimary = Cobalt,
    outline = Color(0xFF8C97B0),
    outlineVariant = Color(0xFF3B4663),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

// Line height in em follows the font size, also when WholeWords makes the font smaller.
private fun style(size: TextUnit, weight: FontWeight, lineHeight: TextUnit) =
    TextStyle(fontSize = size, fontWeight = weight, lineHeight = lineHeight)

/** The sizes at the phone's default setting. Few steps, clearly different from each other. */
val LibraryTypography = Typography(
    headlineLarge = style(34.sp, FontWeight.ExtraBold, 1.1.em),
    titleLarge = style(22.sp, FontWeight.Bold, 1.25.em),
    bodyLarge = style(18.sp, FontWeight.Normal, 1.45.em),
    labelLarge = style(18.sp, FontWeight.SemiBold, 1.25.em),
    bodyMedium = style(16.sp, FontWeight.Normal, 1.4.em),
    // Material blends this one with bodyLarge for the label of a text field. Blending em with the
    // default's sp crashes, so both need the same unit.
    bodySmall = style(16.sp, FontWeight.Normal, 1.4.em),
)

private val LibraryShapes = Shapes(
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(4.dp),
)

/** Spacing and sizes in dp: they do not grow with the text, so large text keeps its room. */
object Space {
    val small = 8.dp
    val medium = 16.dp
    val large = 28.dp
    val screenEdge = 20.dp

    /** The least height of anything that can be pressed. Never a fixed height. */
    val control = 56.dp

    /** Keeps lines readable on tablets. */
    val contentWidth = 560.dp
}

@Composable
fun LibraryTheme(
    colors: ColorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
    typography: Typography = systemSized(LibraryTypography),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colors, LibraryShapes, typography, content)
}
