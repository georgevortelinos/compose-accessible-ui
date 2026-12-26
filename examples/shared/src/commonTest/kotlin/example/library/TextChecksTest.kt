package example.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

    @Test
    fun aSmallButton() = runComposeUiTest {
        setContent { LightPhone { Text("X", Modifier.size(24.dp).clickable {}) } }
        assertFails { assertPressablesAreAtLeast() }
    }
}
