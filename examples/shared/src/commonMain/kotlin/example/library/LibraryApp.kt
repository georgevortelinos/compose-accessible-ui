package example.library

import androidx.compose.runtime.Composable
import example.library.home.EnglishHome
import example.library.home.GreekHome
import example.library.home.Home
import example.library.looks.Direction
import example.library.looks.EnglishLoans
import example.library.looks.GreekLoans
import example.library.looks.LoansPage
import example.library.theme.LibraryTheme

/**
 * [BookBefore] is the wrong version, to compare. [Wishes] is made for listening.
 * [App] has all of them behind a bottom bar. The last three are one page in three looks.
 */
enum class ExamplePage {
    Book, BookBefore, Card, Wishes, App, Poster, Slip, Shelf;

    companion object {
        /** The page called [name], in small or large letters, or the book page. */
        fun named(name: String?) = entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: Book
    }
}

@Composable
fun LibraryApp(page: ExamplePage, greek: Boolean, onBack: () -> Unit) {
    val book = if (greek) GreekBook else EnglishBook
    when (page) {
        ExamplePage.BookBefore -> BookPageBefore(book)
        ExamplePage.Book -> LibraryTheme { BookPage(book, onBack) }
        ExamplePage.Card -> LibraryTheme { CardPage(if (greek) GreekCard else EnglishCard, onBack) }
        ExamplePage.Wishes -> LibraryTheme { WishPage(if (greek) GreekWishes else EnglishWishes, onBack) }
        ExamplePage.App -> LibraryTheme { Home(if (greek) GreekHome else EnglishHome) }
        ExamplePage.Poster -> Loans(Direction.PosterLook, greek)
        ExamplePage.Slip -> Loans(Direction.SlipLook, greek)
        ExamplePage.Shelf -> Loans(Direction.ShelfLook, greek)
    }
}

@Composable
private fun Loans(direction: Direction, greek: Boolean) =
    LibraryTheme(direction.look) { LoansPage(direction, if (greek) GreekLoans else EnglishLoans) }
