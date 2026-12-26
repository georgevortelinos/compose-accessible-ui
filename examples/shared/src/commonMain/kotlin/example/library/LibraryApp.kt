package example.library

import androidx.compose.runtime.Composable
import example.library.theme.LibraryTheme

/** Shows the example screen. [before] shows the wrong version, to compare. */
@Composable
fun LibraryApp(before: Boolean, greek: Boolean, onBack: () -> Unit) {
    val text = if (greek) GreekBook else EnglishBook
    if (before) BookPageBefore(text) else LibraryTheme { BookPage(text, onBack) }
}
