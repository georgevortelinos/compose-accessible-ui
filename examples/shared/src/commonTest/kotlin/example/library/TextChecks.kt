package example.library

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlin.test.assertTrue

private val isText = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
private val isPressable = SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)

private val SemanticsNode.text: String
    get() = config.getOrNull(SemanticsProperties.Text)?.joinToString() ?: "node $id"

/** A field holds its own label and help, and an email address has no words, so it has its own check. */
private val SemanticsNode.isField: Boolean get() = SemanticsProperties.EditableText in config

private val SemanticsNode.parents: Sequence<SemanticsNode> get() = generateSequence(parent) { it.parent }

private val SemanticsNode.isInsideField: Boolean get() = parents.any { it.isField }

/** `performScrollTo` stops at the nearest thing that scrolls. For a label or help text that is its field. */
private fun SemanticsNode.scrollPageTo() {
    val page = parents.firstOrNull { !it.isField && SemanticsActions.ScrollBy in it.config } ?: return
    val distance = positionInRoot.y - page.boundsInRoot.top
    page.config[SemanticsActions.ScrollBy].action?.invoke(0f, distance)
}

private val SemanticsNode.typed: String
    get() = config.getOrNull(SemanticsProperties.EditableText)?.text.orEmpty()

private fun TextLayoutResult.isWiderThan(field: SemanticsNode): Boolean =
    (0 until lineCount).any { getLineRight(it) - getLineLeft(it) > field.size.width }

private val SemanticsNode.layoutResult: TextLayoutResult?
    get() = mutableListOf<TextLayoutResult>()
        .also { results ->
            val ask = config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
            if (ask == null || !ask(results)) return null
        }
        .firstOrNull()

/** Everything that is wrong with the text on screen, in words. Empty when all is well. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.textProblems(): List<String> = buildList {
    val texts = onAllNodes(isText, useUnmergedTree = true)
    repeat(texts.fetchSemanticsNodes().size) { index ->
        // A text outside a scrolling parent cannot be scrolled to. It is checked where it is.
        try {
            texts[index].performScrollTo()
        } catch (_: AssertionError) {
        }
        waitForIdle()
        texts.fetchSemanticsNodes()[index].let { if (it.isInsideField) runOnIdle(it::scrollPageTo) }
        waitForIdle()
        val all = texts.fetchSemanticsNodes()
        val node = all[index]
        if (node.isField) {
            node.layoutResult?.let { if (it.isWiderThan(node)) add("Typed text is partly hidden: ${node.typed}") }
            return@repeat
        }
        if (node.text.isBlank()) return@repeat
        val result = node.layoutResult ?: return@repeat

        if (result.isCutOff()) add("Cut off: ${node.text}")
        if ((0 until result.lineCount).any(result::isLineEllipsized)) add("Ends in dots: ${node.text}")
        result.splitWord()?.let { add("Word cut in two ($it): ${node.text}") }

        // Taller than the screen is fine when it scrolls, so compare the width, and the height
        // only up to what could be visible at all.
        val visible = node.boundsInRoot
        val root = onRootSize()
        if (visible.width < node.size.width - 1) add("Outside the screen: ${node.text}")
        if (visible.height < min(node.size.height.toFloat(), root.height / 3) - 1) {
            add("Hidden behind something: ${node.text}")
        }
        all.filter { it.id != node.id && !it.isField && it.text.isNotBlank() && it.boundsInRoot.overlapsMoreThanAPixel(visible) }
            .forEach { add("Overlap: ${node.text} / ${it.text}") }
    }
}.distinct()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.onRootSize(): Rect =
    onAllNodes(SemanticsMatcher("root") { it.isRoot }).fetchSemanticsNodes().first().boundsInRoot

/**
 * Not `hasVisualOverflow`: for a plain `Text` it is also true when the text is only narrower than
 * the room it was offered (seen in 1.13.0, on Android and iOS).
 */
private fun TextLayoutResult.isCutOff(): Boolean =
    multiParagraph.didExceedMaxLines ||
        multiParagraph.height > size.height + 1 ||
        (0 until lineCount).any { getLineRight(it) - getLineLeft(it) > size.width + 1 }

/** A line that ends inside a word, for example "Bibli" + "othek". Hyphenated words are fine. */
private fun TextLayoutResult.splitWord(): String? {
    val text = layoutInput.text.text
    return (0 until lineCount - 1).firstNotNullOfOrNull { line ->
        val end = getLineEnd(line)
        val isSplit = end in 1 until text.length && text[end - 1].isLetter() && text[end].isLetter()
        if (isSplit) text.substring(getLineStart(line), end) + "|" + text.substring(end).take(5) else null
    }
}

private fun Rect.overlapsMoreThanAPixel(other: Rect): Boolean =
    min(right, other.right) - maxOf(left, other.left) > 1 && min(bottom, other.bottom) - maxOf(top, other.top) > 1

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.assertTextIsReadable() {
    val problems = textProblems()
    assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "\n"))
}

/** Checks the size that people see, not the invisible area that Compose adds around small controls. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.assertPressablesAreAtLeast(size: Dp = 48.dp) {
    val least = with(density) { size.toPx() } - 1
    val tooSmall = onAllNodes(isPressable).fetchSemanticsNodes()
        .filter { it.size.width < least || it.size.height < least }
        .map { "${it.text}: ${it.size}" }
    assertTrue(tooSmall.isEmpty(), "Smaller than $size: $tooSmall")
}
