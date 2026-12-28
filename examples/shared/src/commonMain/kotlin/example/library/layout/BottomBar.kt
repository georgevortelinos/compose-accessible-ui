package example.library.layout

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import example.library.theme.Space

/**
 * Names may shrink to three quarters to stay in one row: from 16 sp to 12, which is Material's own
 * size for them. After that, the bar gets a second row.
 */
private const val LEAST_SHARE = 0.75f

private val sides = 4.dp

/**
 * The main places of the app, each with an icon and its name.
 *
 * All names have one size: the wanted one, or a little less when the longest name needs it. When
 * that is not enough, the bar gets two rows, instead of tiny letters or names cut in two.
 *
 * Material's `NavigationBar` has only one row, and each of its names wraps for itself.
 */
@Composable
fun BottomBar(
    names: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    icon: DrawScope.(index: Int, ink: Color) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            BoxWithConstraints {
                val style = MaterialTheme.typography.bodySmall
                val longest = widest(names, style, padding = 0.dp)
                val oneRow = maxWidth / names.size - sides * 2 >= longest * LEAST_SHARE
                val inRow = if (oneRow) names.size else (names.size + 1) / 2
                val share = ((maxWidth / inRow - sides * 2) / longest).coerceAtMost(1f)
                // In pixels: Android does not scale all sizes in sp by the same amount.
                val size = with(LocalDensity.current) { (style.fontSize.toPx() * share * 0.98f).toSp() }
                val shared = if (share < 1f) style.copy(fontSize = size) else style

                Column(Modifier.selectableGroup()) {
                    names.indices.chunked(inRow).forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { index ->
                                Place(names[index], shared, index == selected, { onSelect(index) }, Modifier.weight(1f)) {
                                    icon(index, it)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The line above the chosen place shows it without colour. Screen readers say "selected". */
@Composable
private fun Place(
    name: String,
    style: TextStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: DrawScope.(ink: Color) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val ink = if (selected) colors.primary else colors.onSurfaceVariant
    Column(
        modifier.selectable(selected, role = Role.Tab, onClick = onClick).heightIn(min = Space.control),
        Arrangement.spacedBy(2.dp),
        Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth(0.6f).height(4.dp).background(if (selected) ink else Color.Transparent))
        Canvas(Modifier.size(24.dp)) { icon(ink) }
        Text(name, Modifier.padding(sides, 0.dp, sides, 6.dp), ink, softWrap = false, style = style)
    }
}

/**
 * A page with a [bar] below it. The page must not leave room for the home indicator again, because
 * the bar has done it. While someone types, the bar is hidden: the field needs the room.
 */
@Composable
fun PageAboveBar(bar: @Composable () -> Unit, page: @Composable () -> Unit) {
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Column {
        val done = if (typing) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
        Box(Modifier.weight(1f).consumeWindowInsets(done)) { page() }
        if (!typing) bar()
    }
}
