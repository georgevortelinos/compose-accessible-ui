package example.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import example.library.layout.BesideOrBelow
import example.library.layout.SideBySide
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/** Each check must notice the mistake that it is for, and stay quiet about good text. */
@OptIn(ExperimentalTestApi::class)
class TextChecksTest : ScreenTest() {

    private fun problems(content: @Composable () -> Unit): List<String> {
        var found = emptyList<String>()
        runComposeUiTest {
            setContent { LightPhone(content) }
            found = textProblems()
        }
        return found
    }

    private fun assertFinds(problem: String, content: @Composable () -> Unit) {
        val found = problems(content)
        assertTrue(found.any { it.startsWith(problem) }, "Expected \"$problem\", found $found")
    }

    @Test
    fun goodTextHasNoProblems() =
        assertEquals(emptyList(), problems { Column { Text("Opening hours"); Text("From nine to five") } })

    @Test
    fun aFixedHeight() = assertFinds("Cut off") {
        Text("Open every day from nine to five", Modifier.width(80.dp).height(24.dp))
    }

    @Test
    fun dots() = assertFinds("Ends in dots") {
        Text(
            "Open every day from nine to five",
            Modifier.width(80.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

    @Test
    fun aSplitWord() = assertFinds("Word cut in two") { Text("Encyclopaedia", Modifier.width(50.dp)) }

    @Test
    fun overlap() = assertFinds("Overlap") {
        Box {
            Text("Opening hours")
            Text("Address", Modifier.offset(y = 6.dp))
        }
    }

    @Test
    fun aParentThatIsTooLow() = assertFinds("Hidden behind") {
        Box(Modifier.height(8.dp).clipToBounds()) { Text("Opening hours", Modifier.requiredHeight(40.dp)) }
    }

    /** Rows of different heights: after scrolling there are fewer texts on the page than before. */
    private fun longList(extra: @Composable () -> Unit = {}): @Composable () -> Unit = {
        LazyColumn(Modifier.fillMaxSize()) {
            item { Text("Opening hours", Modifier.semantics { heading() }) }
            items(14) { Text("Small $it") }
            items(12) { Text("Tall $it", Modifier.height(260.dp)) }
            item { extra() }
            items(14) { Text("Last $it") }
        }
    }

    @Test
    fun aGoodListHasNoProblems() = assertEquals(emptyList(), problems(longList()))

    @Test
    fun aSplitWordFarDownAList() =
        assertFinds("Word cut in two", longList { Text("Encyclopaedia", Modifier.width(50.dp)) })

    @Test
    fun aFixedHeightFarDownAList() =
        assertFinds("Cut off", longList { Text("Open every day from nine to five", Modifier.width(80.dp).height(24.dp)) })

    @Test
    fun overlapFarDownAList() = assertFinds("Overlap", longList {
        Box { Text("Opening hours"); Text("Address", Modifier.offset(y = 6.dp)) }
    })

    @Test
    fun aSplitWordInARowInsideAList() = assertFinds("Word cut in two", longList {
        LazyRow { items(12) { Text("Shelf $it", Modifier.width(90.dp)) }; item { Text("Encyclopaedia", Modifier.width(50.dp)) } }
    })

    @Test
    fun aSmallButtonFarDownAList() = runComposeUiTest {
        setContent { LightPhone(longList { Text("X", Modifier.size(24.dp).clickable {}) }) }
        assertFails { assertPressablesAreAtLeast() }
    }

    /** The list is back at its start, so the title is there for the next check. */
    @Test
    fun theSpokenCheckWorksAfterTheOthers() = runComposeUiTest {
        setContent { LightPhone(longList()) }
        textProblems()
        assertEquals(emptyList(), spokenProblems())
    }

    /** `BoxWithConstraints` would crash here. */
    @Test
    fun theLayoutsCanSayHowLargeTheyWantToBe() = runComposeUiTest {
        setContent {
            LightPhone {
                Column(Modifier.width(IntrinsicSize.Max)) {
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        SideBySide(8.dp) { Text("Opening hours"); Text("Address") }
                    }
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        BesideOrBelow(40.dp, 8.dp, { Text("9") }, { Text("From nine to five") })
                    }
                }
            }
        }
        assertTextIsReadable()
    }

    @Test
    fun aSmallButton() = runComposeUiTest {
        setContent { LightPhone { Text("X", Modifier.size(24.dp).clickable {}) } }
        assertFails { assertPressablesAreAtLeast() }
    }
}
