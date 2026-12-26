package example.library

import androidx.compose.runtime.Composable
import example.library.theme.LibraryTheme

enum class ExamplePage { Book, BookBefore, Card }

/** Shows one of the example pages. [ExamplePage.BookBefore] is the wrong version, to compare. */
@Composable
fun LibraryApp(page: ExamplePage, greek: Boolean, onBack: () -> Unit) {
    val book = if (greek) GreekBook else EnglishBook
    when (page) {
        ExamplePage.BookBefore -> BookPageBefore(book)
        ExamplePage.Book -> LibraryTheme { BookPage(book, onBack) }
        ExamplePage.Card -> LibraryTheme { CardPage(if (greek) GreekCard else EnglishCard, onBack) }
    }
}
