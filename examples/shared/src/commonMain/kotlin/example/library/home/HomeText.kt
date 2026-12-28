package example.library.home

import example.library.BookText
import example.library.CardText
import example.library.EnglishBook
import example.library.EnglishCard
import example.library.EnglishWishes
import example.library.GreekBook
import example.library.GreekCard
import example.library.GreekWishes
import example.library.WishText
import example.library.looks.EnglishLoans
import example.library.looks.GreekLoans
import example.library.looks.LoansText

/** All words of the app. [places] are the names in the bottom bar. */
class HomeText(
    val places: List<String>,
    val title: String,
    /** Title and author. */
    val books: List<Pair<String, String>>,
    val book: BookText,
    val wishes: WishText,
    val loans: LoansText,
    val card: CardText,
)

val EnglishHome = HomeText(
    places = listOf("Books", "Wishes", "Loans", "Account"),
    title = "All books",
    books = listOf(
        "The Lighthouse Keeper's Handbook" to "Iris Calloway",
        "Bread for Beginners" to "Tomas Reed",
        "A Short History of Rain" to "Nadia Holm",
        "Letters from the Harbour" to "Iris Calloway",
        "Small Gardens, Large Plans" to "Owen Marsh",
        "How Bridges Stand" to "Lena Vogt",
        "The Night Bus" to "Samir Adel",
        "Knots and Other Friends" to "Tomas Reed",
        "A Year Without Maps" to "Clara Lind",
        "Bees on the Roof" to "Owen Marsh",
    ),
    book = EnglishBook,
    wishes = EnglishWishes,
    loans = EnglishLoans,
    card = EnglishCard,
)

val GreekHome = HomeText(
    places = listOf("Βιβλία", "Επιθυμίες", "Δανεισμοί", "Λογαριασμός"),
    title = "Όλα τα βιβλία",
    books = listOf(
        "Το εγχειρίδιο του φαροφύλακα" to "Ίρις Κάλογουεϊ",
        "Ψωμί για αρχάριους" to "Τόμας Ριντ",
        "Μικρή ιστορία της βροχής" to "Νάντια Χολμ",
        "Γράμματα από το λιμάνι" to "Ίρις Κάλογουεϊ",
        "Μικροί κήποι, μεγάλα σχέδια" to "Όουεν Μαρς",
        "Πώς στέκονται οι γέφυρες" to "Λένα Φογκτ",
        "Το νυχτερινό λεωφορείο" to "Σαμίρ Άντελ",
        "Κόμποι και άλλοι φίλοι" to "Τόμας Ριντ",
        "Ένας χρόνος χωρίς χάρτες" to "Κλάρα Λιντ",
        "Μέλισσες στην ταράτσα" to "Όουεν Μαρς",
    ),
    book = GreekBook,
    wishes = GreekWishes,
    loans = GreekLoans,
    card = GreekCard,
)
