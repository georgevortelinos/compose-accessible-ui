package example.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import example.library.layout.ActionScreen
import example.library.layout.SideBySide
import example.library.theme.Space

/** AFTER: the same content, with a look of its own, that still works at the largest text size. */
@Composable
fun BookPage(text: BookText, onBack: () -> Unit) {
    var borrowed by rememberSaveable { mutableStateOf(false) }
    var remembered by rememberSaveable { mutableStateOf(false) }

    ActionScreen(
        name = text.title,
        action = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.small)) {
                News(if (borrowed) text.borrowed else text.copies)
                MainButton(text.borrow) { borrowed = true }
            }
        },
        afterAction = { SecondButton(text.sample) {} },
    ) {
        BackButton(text.back, onBack)
        Cover()
        Column(verticalArrangement = Arrangement.spacedBy(Space.small)) {
            Words(text.title, MaterialTheme.typography.headlineLarge, Modifier.semantics { heading() })
            Words(text.author, MaterialTheme.typography.titleLarge)
        }
        SideBySide(Space.medium) {
            text.facts.forEach { (name, value) -> Fact(name, value) }
        }
        Words(text.about, MaterialTheme.typography.bodyLarge)
        Tick(text.remember, remembered) { remembered = it }
    }
}

/** Decoration: it has no description, so screen readers pass over it. */
@Composable
private fun Cover() {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxWidth().background(colors.primaryContainer).padding(vertical = Space.medium),
        Alignment.Center,
    ) {
        Canvas(Modifier.size(width = 112.dp, height = 152.dp)) {
            drawRect(colors.onPrimaryContainer)
            val beam = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.3f)
                lineTo(size.width, size.height * 0.12f)
                lineTo(size.width, size.height * 0.48f)
                close()
            }
            drawPath(beam, colors.primaryContainer)
            drawRect(Color.White, Offset(size.width * 0.4f, size.height * 0.36f), Size(size.width * 0.2f, size.height * 0.46f))
            drawRect(colors.primaryContainer, Offset(size.width * 0.42f, size.height * 0.24f), Size(size.width * 0.16f, size.height * 0.12f))
            drawRect(Color.White, Offset(0f, size.height * 0.82f), Size(size.width, size.height * 0.04f))
        }
    }
}

/** Read as one item: "Pages, 312". */
@Composable
private fun Fact(name: String, value: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Words(name, MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Words(value, MaterialTheme.typography.titleLarge)
    }
}
