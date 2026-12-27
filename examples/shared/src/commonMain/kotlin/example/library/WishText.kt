package example.library

class Wish(val title: String, val author: String, val stars: Int)

/** The words on the reading list. */
class WishText(
    val back: String,
    val title: String,
    val wishes: List<Wish>,
    /** For people who cannot see the stars: how many of how many. */
    val stars: (Int, Int) -> String,
    val takeOff: String,
    val isOff: String,
    val putBack: String,
    val more: String,
)

val EnglishWishes = WishText(
    back = "All books",
    title = "Your reading list",
    wishes = listOf(
        Wish("Bread for Beginners", "Tomas Reed", 4),
        Wish("A Short History of Rain", "Nadia Holm", 5),
        Wish("Letters from the Harbour", "Iris Calloway", 3),
    ),
    stars = { filled, all -> "$filled of $all stars" },
    takeOff = "Take off the list",
    isOff = "It is off your list.",
    putBack = "Put it back",
    more = "Find more books",
)

val GreekWishes = WishText(
    back = "Όλα τα βιβλία",
    title = "Βιβλία που θέλετε να διαβάσετε",
    wishes = listOf(
        Wish("Ψωμί για αρχάριους", "Τόμας Ριντ", 4),
        Wish("Μικρή ιστορία της βροχής", "Νάντια Χολμ", 5),
        Wish("Γράμματα από το λιμάνι", "Ίρις Κάλογουεϊ", 3),
    ),
    stars = { filled, all -> "$filled από $all αστέρια" },
    takeOff = "Αφαίρεση από τη λίστα",
    isOff = "Δεν είναι πια στη λίστα σας.",
    putBack = "Επιστροφή στη λίστα",
    more = "Βρείτε κι άλλα βιβλία",
)
