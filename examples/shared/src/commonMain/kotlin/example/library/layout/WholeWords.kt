package example.library.layout

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Keeps [size], and goes below it only when one word is wider than the line and would be cut in
 * two. It never makes text smaller to save lines.
 *
 *     Text(title, style = style, autoSize = WholeWords(style.fontSize))
 *
 * Give the style a `lineHeight` in `em`. In `sp` it keeps its size when the letters shrink, and the
 * lines stand too far apart.
 */
data class WholeWords(val size: TextUnit, val smallest: TextUnit = 14.sp) : TextAutoSize {

    override fun TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints,
        text: AnnotatedString,
    ): TextUnit {
        if (!constraints.hasBoundedWidth) return size
        var current = size
        // Font sizes are rounded and Android scales them unevenly, so check the result again.
        repeat(MAX_TRIES) {
            val widestWord = performLayout(constraints, text, current)
                .multiParagraph.intrinsics.minIntrinsicWidth
            if (widestWord <= constraints.maxWidth || current <= smallest) return current
            val smaller = (current.toPx() * constraints.maxWidth / widestWord * ROUNDING).toSp()
            current = if (smaller < smallest) smallest else smaller
        }
        return current
    }

    private companion object {
        const val MAX_TRIES = 4
        const val ROUNDING = 0.99f
    }
}
