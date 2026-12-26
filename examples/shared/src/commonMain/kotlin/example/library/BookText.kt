package example.library

/**
 * The words on the book page. A real app keeps them in string resources; here they are plain
 * values, so that a test can show both languages on both platforms.
 */
data class BookText(
    val back: String,
    val title: String,
    val author: String,
    val copies: String,
    val facts: List<Pair<String, String>>,
    val about: String,
    val borrow: String,
    val sample: String,
    val remember: String,
    val borrowed: String,
)

val EnglishBook = BookText(
    back = "All books",
    title = "The Lighthouse Keeper's Handbook",
    author = "Iris Calloway",
    copies = "2 copies at Riverside Library",
    facts = listOf("Pages" to "312", "Loan" to "3 weeks"),
    about = "Forty years of storms, repairs and quiet mornings, told by the last keeper of a " +
        "small island light.",
    borrow = "Borrow this book",
    sample = "Read a sample",
    remember = "Add to my reading list",
    borrowed = "Borrowed. Collect it at the front desk.",
)

val GreekBook = BookText(
    back = "Όλα τα βιβλία",
    title = "Το εγχειρίδιο του φαροφύλακα",
    author = "Ίρις Κάλογουεϊ",
    copies = "2 αντίτυπα στη Δημοτική Βιβλιοθήκη",
    facts = listOf("Σελίδες" to "312", "Δανεισμός" to "3 εβδομάδες"),
    about = "Σαράντα χρόνια με καταιγίδες, επισκευές και ήσυχα πρωινά, από τον τελευταίο " +
        "φαροφύλακα ενός μικρού νησιού.",
    borrow = "Δανειστείτε το βιβλίο",
    sample = "Διαβάστε ένα απόσπασμα",
    remember = "Προσθήκη στη λίστα ανάγνωσης",
    borrowed = "Το δανειστήκατε. Παραλάβετέ το από την υποδοχή.",
)
