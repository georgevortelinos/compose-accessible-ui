package example.library.looks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import example.library.MainButton
import example.library.News
import example.library.layout.ActionScreen
import example.library.theme.Look
import example.library.theme.Poster
import example.library.theme.Shelf
import example.library.theme.Slip
import example.library.theme.Space

/** The same page, with the same words and the same order, in three directions. */
enum class Direction(val look: Look) {
    PosterLook(Poster),
    SlipLook(Slip),
    ShelfLook(Shelf),
}

@Composable
fun LoansPage(direction: Direction, text: LoansText, onOpen: (Loan) -> Unit = {}) = when (direction) {
    Direction.PosterLook -> LoansScreen(text, field = { PosterField(text, onOpen) }) { PosterRows(text, onOpen) }
    Direction.SlipLook -> LoansScreen(text) { SlipRows(text, onOpen) }
    Direction.ShelfLook -> LoansScreen(text) { ShelfPile(text, onOpen) }
}

@Composable
private fun LoansScreen(
    text: LoansText,
    field: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var renewed by rememberSaveable { mutableStateOf(false) }
    ActionScreen(
        name = text.title,
        action = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.small)) {
                if (renewed) News(text.renewed)
                MainButton(text.renew) { renewed = true }
            }
        },
        field = field,
        content = content,
    )
}
