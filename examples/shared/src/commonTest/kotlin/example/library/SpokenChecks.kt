package example.library

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import kotlin.test.assertTrue

private val anything = SemanticsMatcher("anything") { true }

/** What a screen reader can say about a node: its description, or else its words. */
private val SemanticsNode.spoken: String
    get() = (config.getOrNull(SemanticsProperties.ContentDescription)
        ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }).orEmpty().joinToString()

/** Both readers add the words inside a button to a description that is on the button itself. */
private fun SemanticsNode.saysItsNameTwice(): Boolean {
    val description = config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: return false
    return SemanticsActions.OnClick in config && children.any { child -> child.spoken.isNotBlank() && child.spoken in description }
}

/**
 * Mistakes that can be heard but not seen.
 *
 * @param justOpened false after something was pressed. A message that is there then is right: it was
 *   not read before the title.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.spokenProblems(justOpened: Boolean = true): List<String> = buildList {
    val atFirst = nodesNow(anything)
    if (atFirst.none { SemanticsProperties.Heading in it.config }) add("No heading")
    if (justOpened) {
        atFirst.filter { SemanticsProperties.LiveRegion in it.config && it.spoken.isNotBlank() }
            .forEach { add("Is read before the title when the page opens: ${it.spoken}") }
    }
    onEveryPartOfThePage { addAll(problemsInNames()) }
}.distinct()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.problemsInNames(): List<String> = buildList {
    val nodes = nodesNow(anything)
    val pressable = nodes.filter { SemanticsActions.OnClick in it.config }
    pressable.filter { it.spoken.isBlank() }.forEach { add("Has no name: ${it.boundsInRoot}") }
    pressable.map { it.spoken }.filter { it.isNotBlank() }.groupingBy { it }.eachCount()
        .filterValues { it > 1 }.keys.forEach { add("Several buttons have this name: $it") }
    nodesNow(anything, unmerged = true)
        .filter { it.saysItsNameTwice() }.forEach { add("Says its name twice: ${it.spoken}") }
    nodes.filter { it.spoken.isNotBlank() && it.spoken.none(Char::isLetterOrDigit) }
        .forEach { add("Only signs, no words: ${it.spoken}") }
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.assertMakesSenseWhenSpoken(justOpened: Boolean = true) {
    val problems = spokenProblems(justOpened)
    assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "\n"))
}
