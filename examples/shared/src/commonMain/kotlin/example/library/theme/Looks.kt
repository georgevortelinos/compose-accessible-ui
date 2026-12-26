package example.library.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A library poster: one flat marigold field up to the edges, very heavy type, square corners. */
val Poster = Look(
    light = Palette(
        background = Color.White,
        text = Color(0xFF14213D),
        quietText = Color(0xFF47526B),
        line = Color(0xFF6B7690),
        action = Color(0xFF1B3FA8),
        onAction = Color.White,
        field = Color(0xFFFFB81C),
        onField = Color(0xFF14213D),
        error = Color(0xFFB3261E),
        onError = Color.White,
    ).toColorScheme(),
    // The field goes behind the clock, which is white in dark mode, so it has to be dark here:
    // the poster at night, with the marigold in its letters.
    dark = Palette(
        background = Color(0xFF0E1526),
        text = Color(0xFFF1F3F9),
        quietText = Color(0xFFC0C8DA),
        line = Color(0xFF8C97B0),
        action = Color(0xFFFFC74D),
        onAction = Color(0xFF14213D),
        field = Color(0xFF223259),
        onField = Color(0xFFFFC74D),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
    ).toColorScheme(),
    typography = typography(display = 64.sp, headline = 34.sp, title = 22.sp, weight = FontWeight.ExtraBold),
    shapes = corners(2.dp),
)

/** The slip in the back of a library book: ruled lines, and dates from a rubber stamp. */
val Slip = Look(
    light = Palette(
        background = Color(0xFFF3F7F6),
        text = Color(0xFF1D2B2A),
        quietText = Color(0xFF4A5C5A),
        line = Color(0xFF5E8C94),
        action = Color(0xFF1D2B2A),
        onAction = Color.White,
        field = Color(0xFFF3F7F6),
        onField = Color(0xFFB4232C),
        error = Color(0xFFA3222A),
        onError = Color.White,
    ).toColorScheme(),
    dark = Palette(
        background = Color(0xFF131C1C),
        text = Color(0xFFE6EFED),
        quietText = Color(0xFFB2C2BF),
        line = Color(0xFF6F9AA1),
        action = Color(0xFFE6EFED),
        onAction = Color(0xFF131C1C),
        field = Color(0xFF131C1C),
        onField = Color(0xFFFF9A94),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
    ).toColorScheme(),
    typography = typography(
        display = 40.sp,
        headline = 28.sp,
        title = 20.sp,
        weight = FontWeight.Bold,
        titles = FontFamily.Monospace,
    ),
    shapes = corners(0.dp),
)

/** A pile of books on a shelf. Every loan is a book, and larger text makes a thicker book. */
val Shelf = Look(
    light = Palette(
        background = Color(0xFFDCEBF2),
        text = Color(0xFF17303B),
        quietText = Color(0xFF3A5360),
        line = Color(0xFF557482),
        action = Color(0xFF17303B),
        onAction = Color.White,
        field = Color(0xFFDCEBF2),
        onField = Color(0xFF17303B),
        error = Color(0xFF9C1F1F),
        onError = Color.White,
    ).toColorScheme(),
    dark = Palette(
        background = Color(0xFF10212A),
        text = Color(0xFFE4F0F5),
        quietText = Color(0xFFB4C8D1),
        line = Color(0xFF7F9DAA),
        action = Color(0xFFE4F0F5),
        onAction = Color(0xFF10212A),
        field = Color(0xFF10212A),
        onField = Color(0xFFE4F0F5),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
    ).toColorScheme(),
    typography = typography(
        display = 44.sp,
        headline = 36.sp,
        title = 22.sp,
        weight = FontWeight.Bold,
        titles = FontFamily.Serif,
    ),
    shapes = corners(28.dp),
)

/** Book covers keep their colours in the dark, like real books. White text on all of them. */
val BookCovers = listOf(Color(0xFFC2371F), Color(0xFF1F6B4A), Color(0xFF27408B), Color(0xFF7A4B12))
