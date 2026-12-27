package example.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import example.library.layout.WholeWords
import example.library.theme.Space

// The small parts that both example pages are made of.

/** All text on the page goes through here, so that no word is ever cut in two. */
@Composable
internal fun Words(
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
internal fun BackButton(text: String, onClick: () -> Unit, color: Color = Color.Unspecified) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = Space.control),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(vertical = Space.small),
    ) {
        Words(text, MaterialTheme.typography.labelLarge, color = color)
    }
}

/**
 * Something that has just happened. Screen readers say it when it appears, so show it only then: a
 * [News] that is there from the start is read before the title of the page. It is next to the
 * button that caused it, because with large text only a small part of the page is visible.
 */
@Composable
internal fun News(text: String) {
    Words(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** The whole row can be pressed, and is read as one checkbox. */
@Composable
internal fun Tick(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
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
internal fun MainButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = Space.control),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(Space.small),
    ) {
        Words(text, MaterialTheme.typography.labelLarge, align = TextAlign.Center)
    }
}

/** @param spoken for a button that is repeated in a list: the visible words first, then what it is about. */
@Composable
internal fun SecondButton(text: String, spoken: String? = null, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = Space.control),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(Space.small),
    ) {
        // On the text, not on the button: there, the visible words would be read as well.
        val name = if (spoken == null) Modifier else Modifier.semantics { contentDescription = spoken }
        Words(text, MaterialTheme.typography.labelLarge, name, TextAlign.Center)
    }
}
