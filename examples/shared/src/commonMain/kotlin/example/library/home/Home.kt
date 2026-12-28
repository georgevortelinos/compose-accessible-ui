package example.library.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import example.library.BookPage
import example.library.CardPage
import example.library.WishPage
import example.library.Words
import example.library.layout.BottomBar
import example.library.layout.PageAboveBar
import example.library.looks.Direction
import example.library.looks.LoansPage
import example.library.theme.Space

/** The example pages as one small app. A real app would use a navigation library here. */
@Composable
fun Home(text: HomeText) {
    var place by rememberSaveable { mutableIntStateOf(0) }
    var bookIsOpen by rememberSaveable { mutableStateOf(false) }

    // A page with one task of its own has no bar. That leaves the room to the task and its button.
    if (bookIsOpen) return BookPage(text.book) { bookIsOpen = false }

    PageAboveBar(bar = { BottomBar(text.places, place, { place = it }) { index, ink -> drawPlace(index, ink) } }) {
        when (place) {
            0 -> BookList(text) { bookIsOpen = true }
            1 -> WishPage(text.wishes) { place = 0 }
            2 -> LoansPage(Direction.PosterLook, text.loans)
            else -> CardPage(text.card) { place = 0 }
        }
    }
}

@Composable
private fun BookList(text: HomeText, onOpen: () -> Unit) {
    Surface(Modifier.fillMaxSize().semantics { paneTitle = text.title }, color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(Space.screenEdge),
            verticalArrangement = Arrangement.spacedBy(Space.small),
        ) {
            item {
                Words(text.title, MaterialTheme.typography.headlineLarge, Modifier.semantics { heading() })
            }
            items(text.books) { (title, author) ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onOpen)
                        .heightIn(min = Space.control)
                        .padding(vertical = Space.small),
                ) {
                    Words(title, MaterialTheme.typography.titleLarge)
                    Words(author, MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/** Decoration: the name below each icon says what it is. */
private fun DrawScope.drawPlace(index: Int, ink: Color) {
    val unit = size.width / 12
    val line = Stroke(unit)
    fun box(x: Int, y: Int, width: Int, height: Int) =
        drawRect(ink, Offset(x * unit, y * unit), Size(width * unit, height * unit), style = line)
    fun line(x1: Int, y1: Int, x2: Int, y2: Int) =
        drawLine(ink, Offset(x1 * unit, y1 * unit), Offset(x2 * unit, y2 * unit), unit)
    when (index) {
        0 -> { box(1, 2, 5, 8); box(6, 2, 5, 8) } // an open book
        1 -> { line(3, 1, 3, 11); line(9, 1, 9, 11); line(3, 1, 9, 1); line(3, 11, 6, 8); line(6, 8, 9, 11) } // a bookmark
        2 -> { box(1, 2, 10, 9); line(1, 5, 11, 5); line(4, 0, 4, 3); line(8, 0, 8, 3) } // a calendar
        else -> { box(1, 2, 10, 8); line(3, 5, 6, 5); line(3, 7, 9, 7) } // a library card
    }
}
