package example.library.looks

class Loan(val title: String, val author: String, val date: String, val left: String)

/** The words on the page of borrowed books. The loan that ends first comes first. */
class LoansText(
    val title: String,
    val loans: List<Loan>,
    val renew: String,
    val renewed: String,
)

val EnglishLoans = LoansText(
    title = "Your books",
    loans = listOf(
        Loan("The Lighthouse Keeper's Handbook", "Iris Calloway", "19 March", "3 days left"),
        Loan("Bread for Beginners", "Tomas Reed", "2 April", "17 days left"),
        Loan("A Short History of Rain", "Nadia Holm", "9 April", "24 days left"),
    ),
    renew = "Keep them longer",
    renewed = "Done. All three are due on 30 April.",
)

val GreekLoans = LoansText(
    title = "Τα βιβλία σας",
    loans = listOf(
        Loan("Το εγχειρίδιο του φαροφύλακα", "Ίρις Κάλογουεϊ", "19 Μαρτίου", "Μένουν 3 μέρες"),
        Loan("Ψωμί για αρχάριους", "Τόμας Ριντ", "2 Απριλίου", "Μένουν 17 μέρες"),
        Loan("Μικρή ιστορία της βροχής", "Νάντια Χολμ", "9 Απριλίου", "Μένουν 24 μέρες"),
    ),
    renew = "Παράταση δανεισμού",
    renewed = "Έγινε. Και τα τρία επιστρέφονται στις 30 Απριλίου.",
)
