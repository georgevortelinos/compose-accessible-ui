package example.library.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

/**
 * Equal columns while every child fits its column on one line, otherwise one below the other.
 *
 * It measures the real text, so it needs no "large text" limit and also reacts to a longer
 * language, a narrow phone or a split screen.
 */
@Composable
fun SideBySide(space: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { children, constraints ->
        if (children.isEmpty()) return@Layout layout(constraints.minWidth, constraints.minHeight) {}
        val gap = space.roundToPx()
        // No limit when a parent asks how wide this would like to be (`IntrinsicSize`), or scrolls sideways.
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else {
            children.maxOf { it.maxIntrinsicWidth(Constraints.Infinity) } * children.size + gap * (children.size - 1)
        }
        val column = (width - gap * (children.size - 1)) / children.size
        val fits = children.all { it.maxIntrinsicWidth(Constraints.Infinity) <= column }

        val placed = children.map { it.measure(Constraints.fixedWidth(if (fits) column else width)) }
        val height =
            if (fits) placed.maxOf { it.height } else placed.sumOf { it.height } + gap * (placed.size - 1)
        layout(width, height) {
            var position = 0
            placed.forEach {
                if (fits) it.placeRelative(position, 0) else it.placeRelative(0, position)
                position += gap + if (fits) column else it.height
            }
        }
    }
}
