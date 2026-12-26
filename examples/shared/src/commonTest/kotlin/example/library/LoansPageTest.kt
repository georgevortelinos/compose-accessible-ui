package example.library

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import example.library.looks.Direction
import example.library.looks.EnglishLoans
import example.library.looks.GreekLoans
import example.library.looks.LoansPage
import example.library.looks.LoansText
import kotlin.test.Test

/** Every look has to pass the same tests. A look that cannot is not finished. */
@OptIn(ExperimentalTestApi::class)
class LoansPageTest : ScreenTest() {

    private fun test(direction: Direction, text: LoansText, check: ComposeUiTest.() -> Unit) = runComposeUiTest {
        setContent { Phone(direction.look, dark = false) { LoansPage(direction, text) } }
        check()
    }

    private fun readable(direction: Direction) = test(direction, EnglishLoans) {
        assertTextIsReadable()
        assertPressablesAreAtLeast()
        onNodeWithText(EnglishLoans.renew).assertIsDisplayed()
    }

    private fun usableAtTheLargestSize(direction: Direction) {
        useLargestText()
        test(direction, GreekLoans) {
            assertTextIsReadable()
            onNodeWithText(GreekLoans.renew).apply { if (!isDisplayed()) performScrollTo() }.performClick()
            onNodeWithText(GreekLoans.renewed).apply { if (!isDisplayed()) performScrollTo() }.assertIsDisplayed()
        }
    }

    @Test fun posterIsReadable() = readable(Direction.PosterLook)
    @Test fun slipIsReadable() = readable(Direction.SlipLook)
    @Test fun shelfIsReadable() = readable(Direction.ShelfLook)
    @Test fun posterIsUsableAtTheLargestSize() = usableAtTheLargestSize(Direction.PosterLook)
    @Test fun slipIsUsableAtTheLargestSize() = usableAtTheLargestSize(Direction.SlipLook)
    @Test fun shelfIsUsableAtTheLargestSize() = usableAtTheLargestSize(Direction.ShelfLook)
}
