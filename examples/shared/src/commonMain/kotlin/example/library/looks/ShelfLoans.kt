package example.library.looks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import example.library.Words
import example.library.theme.BookCovers
import example.library.theme.Space

/** A pile of books lying on a shelf. The one to bring back first is on top. */
@Composable
internal fun ShelfPile(text: LoansText, onOpen: (Loan) -> Unit) {
    Words(
        text.title,
        MaterialTheme.typography.displayLarge,
        Modifier.padding(top = Space.medium, bottom = Space.large).semantics { heading() },
    )
    Column {
        text.loans.forEachIndexed { index, loan ->
            Book(loan, index, Modifier.padding(start = Uneven[index % Uneven.size]), onOpen)
        }
        Box(
            Modifier.fillMaxWidth().heightIn(min = 10.dp)
                .drawBehind { drawRect(boardColor) },
        )
    }
}

/** Books in a pile do not lie exactly above each other. Small enough to cost no line at large text. */
private val Uneven = listOf(20.dp, 0.dp, 10.dp)
private val boardColor = Color(0xFF8A5A2B)

@Composable
private fun Book(loan: Loan, index: Int, modifier: Modifier, onOpen: (Loan) -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(loan) },
        color = BookCovers[index % BookCovers.size],
        contentColor = Color.White,
    ) {
        Column(
            Modifier
                .heightIn(min = 88.dp)
                // Two bands across the spine, as on an old binding.
                .drawBehind {
                    val band = Size(3.dp.toPx(), size.height)
                    drawRect(Color.White.copy(alpha = 0.55f), Offset(10.dp.toPx(), 0f), band)
                    drawRect(Color.White.copy(alpha = 0.55f), Offset(16.dp.toPx(), 0f), band)
                }
                .padding(start = 32.dp, end = Space.medium, top = Space.medium, bottom = Space.medium),
            Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Words(loan.title, MaterialTheme.typography.titleLarge)
            Words(loan.left, MaterialTheme.typography.bodyLarge)
        }
    }
}
