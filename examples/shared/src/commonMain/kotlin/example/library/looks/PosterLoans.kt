package example.library.looks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import example.library.theme.Space

/** What people came for, as large as a poster: how long they still have. */
@Composable
internal fun PosterField(text: LoansText, onOpen: (Loan) -> Unit) {
    val first = text.loans.first()
    Words(text.title, MaterialTheme.typography.labelLarge, Modifier.semantics { heading() })
    Column(
        Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(first) },
        Arrangement.spacedBy(Space.medium),
    ) {
        Words(first.left, MaterialTheme.typography.displayLarge)
        Words(first.title, MaterialTheme.typography.titleLarge)
    }
}

/** The rest is quiet: no cards, only a heavy line above each book. */
@Composable
internal fun PosterRows(text: LoansText, onOpen: (Loan) -> Unit) {
    text.loans.drop(1).forEach { loan ->
        Column(
            Modifier.fillMaxWidth().heightIn(min = Space.control).clickable(role = Role.Button) { onOpen(loan) },
            Arrangement.spacedBy(4.dp),
        ) {
            HorizontalDivider(thickness = 4.dp, color = MaterialTheme.colorScheme.onBackground)
            Words(loan.title, MaterialTheme.typography.titleLarge, Modifier.padding(top = Space.small))
            Words(loan.left, MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
