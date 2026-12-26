package example.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import example.library.layout.ActionScreen
import example.library.layout.SideBySide
import example.library.layout.WholeWords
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

/** All text on the page goes through here, so that no word is ever cut in two. */
@Composable
private fun Words(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
    color: Color = Color.Unspecified,
) {
    Text(text, modifier, color, WholeWords(style.fontSize), style = style, textAlign = align)
}

/** On iPhone this is the only back button people can see, so it has a word and not only an arrow. */
@Composable
private fun BackButton(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = Space.control),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(vertical = Space.small),
    ) {
        Words(text, MaterialTheme.typography.labelLarge)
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

/**
 * Screen readers say this text when it changes. It is next to the button that changes it, because
 * with large text only a small part of the page is visible.
 */
@Composable
private fun News(text: String) {
    Words(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** The whole row can be pressed, and is read as one checkbox. */
@Composable
private fun Tick(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
            .heightIn(min = Space.control),
        horizontalArrangement = Arrangement.spacedBy(Space.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked, onCheckedChange = null)
        Words(text, MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun MainButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = Space.control),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(Space.small),
    ) {
        Words(text, MaterialTheme.typography.labelLarge, align = TextAlign.Center)
    }
}

@Composable
private fun SecondButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = Space.control),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(Space.small),
    ) {
        Words(text, MaterialTheme.typography.labelLarge, align = TextAlign.Center)
    }
}
