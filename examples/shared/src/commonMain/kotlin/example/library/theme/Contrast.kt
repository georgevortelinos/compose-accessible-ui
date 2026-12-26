package example.library.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** The WCAG contrast ratio of two opaque colours, from 1 (the same) to 21 (black on white). */
fun contrast(a: Color, b: Color): Float {
    val lighter = maxOf(a.luminance(), b.luminance())
    val darker = minOf(a.luminance(), b.luminance())
    return (lighter + 0.05f) / (darker + 0.05f)
}
