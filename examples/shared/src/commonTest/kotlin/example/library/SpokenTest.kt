package example.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import example.library.looks.Direction
import example.library.looks.EnglishLoans
import example.library.looks.LoansPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** These tests find missing and doubled words. They do not replace listening to the page once. */
@OptIn(ExperimentalTestApi::class)
class SpokenTest : ScreenTest() {

    private fun test(page: @Composable () -> Unit, check: ComposeUiTest.() -> Unit) = runComposeUiTest {
        setContent { LightPhone { page() } }
        check()
    }

    @Test fun book() = test({ BookPage(EnglishBook) {} }) { assertMakesSenseWhenSpoken() }
    @Test fun card() = test({ CardPage(EnglishCard) {} }) { assertMakesSenseWhenSpoken() }
    @Test fun wishes() = test({ WishPage(EnglishWishes) {} }) { assertMakesSenseWhenSpoken() }
    @Test fun poster() = test({ LoansPage(Direction.PosterLook, EnglishLoans) }) { assertMakesSenseWhenSpoken() }
    @Test fun slip() = test({ LoansPage(Direction.SlipLook, EnglishLoans) }) { assertMakesSenseWhenSpoken() }
    @Test fun shelf() = test({ LoansPage(Direction.ShelfLook, EnglishLoans) }) { assertMakesSenseWhenSpoken() }

    @Test
    fun aBookIsReadAsOneItemWithItsStars() = test({ WishPage(EnglishWishes) {} }) {
        val book = EnglishWishes.wishes.first()
        val node = onNodeWithText(book.title).fetchSemanticsNode()
        assertEquals(listOf(book.title, book.author), node.config[SemanticsProperties.Text].map { it.text })
        assertEquals(listOf("4 of 5 stars"), node.config[SemanticsProperties.ContentDescription])
    }

    /** The place in the list must not disappear, and the message must be spoken. */
    @Test
    fun aBookThatIsTakenOffKeepsItsPlaceAndCanBePutBack() = test({ WishPage(EnglishWishes) {} }) {
        val book = EnglishWishes.wishes[1]
        onNodeWithContentDescription("${EnglishWishes.takeOff}, ${book.title}").performScrollTo().performClick()
        onNodeWithText(book.title).assertExists()
        val live = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)
        onAllNodes(live and hasText(EnglishWishes.isOff)).assertCountEquals(1)
        onNodeWithContentDescription("${EnglishWishes.putBack}, ${book.title}").performScrollTo().performClick()
        onAllNodes(live).assertCountEquals(0)
    }

    @Test
    fun theListIsReadableAtTheLargestSize() {
        useLargestText()
        test({ WishPage(GreekWishes) {} }) {
            assertTextIsReadable()
            assertPressablesAreAtLeast()
        }
    }

    /** Proves that the check finds each mistake. */
    @Test
    fun theCheckFindsMistakes() = test({
        Column {
            Box(Modifier.size(48.dp).clickable {})
            repeat(2) { TextButton({}) { Text("Remove") } }
            TextButton({}, Modifier.semantics { contentDescription = "Remove, Letters" }) { Text("Remove") }
            Text("★★★★☆")
            News("2 copies")
        }
    }) {
        val problems = spokenProblems()
        listOf("No heading", "Has no name", "Several buttons", "Says its name twice", "Only signs", "Is read before").forEach { problem ->
            assertTrue(problems.any { it.startsWith(problem) }, "$problem is missing in $problems")
        }
    }
}
