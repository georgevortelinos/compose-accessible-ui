package example.library.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** Spacing and sizes in dp: they do not grow with the text, so large text keeps its room. */
object Space {
    val small = 8.dp
    val medium = 16.dp
    val large = 28.dp
    val huge = 48.dp
    val screenEdge = 20.dp

    /** The least height of anything that can be pressed. Never a fixed height. */
    val control = 56.dp

    /** Keeps lines readable on tablets. */
    val contentWidth = 560.dp
}

@Composable
fun LibraryTheme(
    look: Look = Poster,
    dark: Boolean = isSystemInDarkTheme(),
    typography: Typography = systemSized(look.typography),
    content: @Composable () -> Unit,
) {
    MaterialTheme(if (dark) look.dark else look.light, look.shapes, typography, content)
}
