package example.library.looks

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import example.library.Words
import example.library.layout.BesideOrBelow
import example.library.layout.widest
import example.library.theme.Space

private val StampPadding = 10.dp

/** A ruled slip, one line for each book, with its date stamped in front. */
@Composable
internal fun SlipRows(text: LoansText, onOpen: (Loan) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Words(text.title, type.displayLarge, Modifier.padding(vertical = Space.medium).semantics { heading() })
    val dates = widest(text.loans.map { it.date }, type.titleLarge, padding = StampPadding)
    Column {
        HorizontalDivider(thickness = 2.dp, color = colors.outline)
        text.loans.forEachIndexed { index, loan ->
            BesideOrBelow(
                leadWidth = dates,
                space = Space.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onOpen(loan) }
                    .heightIn(min = Space.control)
                    .padding(vertical = Space.medium),
                lead = { Stamp(loan.date, urgent = index == 0) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Words(loan.title, type.bodyLarge)
                        Words(loan.left, type.bodyMedium, color = colors.onSurfaceVariant)
                    }
                },
            )
            HorizontalDivider(color = colors.outline)
        }
    }
}

/** Only the date that comes first has a frame, so the red ink keeps its meaning. */
@Composable
private fun Stamp(date: String, urgent: Boolean) {
    val ink = MaterialTheme.colorScheme.onPrimaryContainer
    val frame = if (urgent) Modifier.border(3.dp, ink) else Modifier
    Box(frame.padding(horizontal = StampPadding, vertical = 6.dp)) {
        Words(date, MaterialTheme.typography.titleLarge, color = ink)
    }
}
