package example.library

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BookPageTest : ScreenTest() {

    private fun test(page: @Composable () -> Unit, check: ComposeUiTest.() -> Unit) = runComposeUiTest {
        setContent { LightPhone { page() } }
        check()
    }

    @Test
    fun englishIsReadableAtTheDefaultSize() =
        test({ BookPage(EnglishBook) {} }) { assertTextIsReadable() }

    @Test
    fun englishIsReadableAtTheLargestSize() {
        useLargestText()
        test({ BookPage(EnglishBook) {} }) { assertTextIsReadable() }
    }

    @Test
    fun greekIsReadableAtTheLargestSize() {
        useLargestText()
        test({ BookPage(GreekBook) {} }) { assertTextIsReadable() }
    }

    @Test
    fun aPersonCanReadAndBorrowInLandscapeAtTheLargestSize() {
        useLargestText()
        useLandscape()
        test({ BookPage(GreekBook) {} }) {
            assertTextIsReadable()
            onNodeWithText(GreekBook.borrow).performScrollTo().assertIsDisplayed().performClick()
            onNodeWithText(GreekBook.borrowed).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun atTheLargestSizeTheMainButtonComesBeforeTheOther() {
        useLargestText()
        useLandscape()
        test({ BookPage(EnglishBook) {} }) {
            val main = onNodeWithText(EnglishBook.borrow).fetchSemanticsNode().positionInRoot.y
            val other = onNodeWithText(EnglishBook.sample).fetchSemanticsNode().positionInRoot.y
            assertTrue(main < other)
        }
    }

    @Test
    fun theMainButtonIsVisibleAtOnceAtTheDefaultSize() =
        test({ BookPage(EnglishBook) {} }) { onNodeWithText(EnglishBook.borrow).assertIsDisplayed() }

    @Test
    fun aPersonCanBorrowAtTheLargestSize() {
        useLargestText()
        test({ BookPage(EnglishBook) {} }) {
            onNodeWithText(EnglishBook.borrow).performScrollTo().assertIsDisplayed().performClick()
            onNodeWithText(EnglishBook.borrowed).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun theWholeRowTicksTheBox() = test({ BookPage(EnglishBook) {} }) {
        onNodeWithText(EnglishBook.remember).performScrollTo().assertIsOff().performClick().assertIsOn()
    }

    @Test
    fun everythingThatCanBePressedIsLargeEnough() =
        test({ BookPage(EnglishBook) {} }) { assertPressablesAreAtLeast() }

    /** Proves that the checks find real problems. */
    @Test
    fun theChecksFindTheProblemsInTheOldPage() {
        useLargestText()
        test({ BookPageBefore(EnglishBook) }) {
            val problems = textProblems()
            println(problems.joinToString("\n"))
            assertTrue(problems.any { "Handbook" in it }, "The title is cut off: $problems")
            assertTrue(problems.any { EnglishBook.borrow in it }, "The button is cut off: $problems")
        }
    }
}
