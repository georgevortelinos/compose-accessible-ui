package example.library.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight

/**
 * One row of a list: a short [lead], such as a date or a price, with a longer [text] beside it. The
 * text goes below when it would get less than half of the width.
 *
 * All rows of a list get the same [leadWidth], see [widest]. The texts then start on one line, and
 * the rows change their shape together.
 */
@Composable
fun BesideOrBelow(
    leadWidth: Dp,
    space: Dp,
    lead: @Composable () -> Unit,
    text: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(listOf(lead, text), modifier) { (leads, texts), constraints ->
        // No limit when a parent asks how wide this would like to be (`IntrinsicSize`), or scrolls sideways.
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else {
            leadWidth.roundToPx() + space.roundToPx() + texts.single().maxIntrinsicWidth(Constraints.Infinity)
        }
        val left = width - leadWidth.roundToPx() - space.roundToPx()
        val beside = left >= width / 2

        val a = leads.single().measure(Constraints(maxWidth = if (beside) leadWidth.roundToPx() else width))
        val b = texts.single().measure(Constraints.fixedWidth(if (beside) left else width))
        val gap = (space / 2).roundToPx()
        val height = if (beside) maxOf(a.height, b.height) else a.height + gap + b.height
        layout(width, constraints.constrainHeight(height)) {
            a.placeRelative(0, 0)
            if (beside) b.placeRelative(width - left, 0) else b.placeRelative(0, a.height + gap)
        }
    }
}

/** The width of the widest of [texts] on one line, plus [padding] on both sides. */
@Composable
fun widest(texts: List<String>, style: TextStyle, padding: Dp): Dp {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val density = LocalDensity.current
    return remember(texts, style, padding, density) {
        with(density) { texts.maxOf { measurer.measure(it, style).size.width + 1 }.toDp() } + padding * 2
    }
}
