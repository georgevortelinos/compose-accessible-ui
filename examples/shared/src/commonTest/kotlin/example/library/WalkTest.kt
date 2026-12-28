package example.library

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import example.library.home.EnglishHome
import example.library.home.GreekHome
import example.library.home.Home
import example.library.home.HomeText
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Goes through the whole app as a person does, and checks every page and every state on the way.
 * It finds what tests of single pages miss: the bar and the page together, and states that only
 * exist after something was pressed.
 */
@OptIn(ExperimentalTestApi::class)
class WalkTest : ScreenTest() {

    /** Collects the problems of all pages, so that one run shows them all. */
    private class Walk(private val test: ComposeUiTest) {
        val problems = mutableListOf<String>()

        fun check(page: String, justOpened: Boolean = true) {
            val found = test.spokenProblems(justOpened) + test.textProblems() + test.smallPressables()
            found.mapTo(problems) { "$page: $it" }
        }
    }

    private fun walk(text: HomeText) = runComposeUiTest {
        setContent { LightPhone { Home(text) } }
        val walk = Walk(this)
        fun press(name: String) = onNodeWithText(name).performClick()
        // Some names are also words on a page.
        fun goTo(index: Int) = onNode(hasText(text.places[index]) and isPlace).performClick().assertIsSelected()

        walk.check("Books")
        press(text.books.first().first)
        walk.check("One book")
        onNodeWithText(text.book.borrow).reach().performClick()
        walk.check("One book, borrowed", justOpened = false)
        onNodeWithText(text.book.back).reach().performClick()

        goTo(1)
        walk.check("Wishes")

        goTo(2)
        walk.check("Loans")
        onNodeWithText(text.loans.renew).reach().performClick()
        walk.check("Loans, renewed", justOpened = false)

        goTo(3)
        walk.check("Card")
        onNodeWithText(text.card.send).reach().performClick()
        walk.check("Card, with errors", justOpened = false)

        assertTrue(walk.problems.isEmpty(), walk.problems.joinToString("\n", prefix = "\n"))
    }

    /** The main button is pinned at some sizes and part of the scrolling page at others. */
    private fun SemanticsNodeInteraction.reach() = apply {
        try {
            performScrollTo()
        } catch (_: AssertionError) {
        }
        assertIsDisplayed()
    }

    private val isPlace = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    @Test fun english() = walk(EnglishHome)
    @Test fun greek() = walk(GreekHome)

    @Test
    fun englishAtTheLargestSize() {
        useLargestText()
        walk(EnglishHome)
    }

    @Test
    fun greekAtTheLargestSize() {
        useLargestText()
        walk(GreekHome)
    }

    @Test
    fun greekAtTheLargestSizeInLandscape() {
        useLargestText()
        useLandscape()
        walk(GreekHome)
    }
}
