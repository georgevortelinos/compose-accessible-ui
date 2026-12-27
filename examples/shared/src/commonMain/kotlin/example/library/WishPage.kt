package example.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import example.library.layout.ActionScreen
import example.library.theme.Space
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val STARS = 5

/** A list that also makes sense when it is only heard. */
@Composable
fun WishPage(text: WishText, onBack: () -> Unit) {
    ActionScreen(name = text.title, action = { MainButton(text.more) {} }) {
        BackButton(text.back, onBack)
        Words(text.title, MaterialTheme.typography.headlineLarge, Modifier.semantics { heading() })
        text.wishes.forEach { WishItem(it, text) }
    }
}

/**
 * A book that is taken off stays in its place until the page is left. If it disappeared, VoiceOver
 * would start again at the top of the page. It is also the way to undo it.
 */
@Composable
private fun WishItem(wish: Wish, text: WishText) {
    var off by rememberSaveable(wish.title) { mutableStateOf(false) }
    Column(Modifier.padding(top = Space.small), Arrangement.spacedBy(Space.small)) {
        // One stop for the book, one for its button. In a list of twenty, that is forty swipes less.
        Column(Modifier.semantics(mergeDescendants = true) {}) {
            Words(wish.title, MaterialTheme.typography.titleLarge)
            Words(wish.author, MaterialTheme.typography.bodyLarge)
            Stars(wish.stars, text.stars(wish.stars, STARS))
        }
        if (off) News(text.isOff)
        val button = if (off) text.putBack else text.takeOff
        SecondButton(button, spoken = "$button, ${wish.title}") { off = !off }
    }
}

/** Signs such as "★★★★☆" are read differently by every voice, so the stars are drawn and described. */
@Composable
private fun Stars(filled: Int, description: String) {
    val ink = MaterialTheme.colorScheme.primary
    val side = with(LocalDensity.current) { 20.sp.toDp() }
    Canvas(Modifier.size(side * STARS, side).semantics { contentDescription = description }) {
        val step = size.width / STARS
        repeat(STARS) { index ->
            val star = star(Offset(step * (index + 0.5f), size.height / 2), step * 0.42f)
            if (index < filled) drawPath(star, ink) else drawPath(star, ink, style = Stroke(step * 0.06f))
        }
    }
}

private fun star(center: Offset, radius: Float) = Path().apply {
    repeat(10) { corner ->
        val length = if (corner % 2 == 0) radius else radius * 0.45f
        val angle = PI * corner / 5 - PI / 2
        val x = center.x + length * cos(angle).toFloat()
        val y = center.y + length * sin(angle).toFloat()
        if (corner == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
