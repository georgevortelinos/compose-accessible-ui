package example.library

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.ScrollAxisRange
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
import androidx.compose.ui.unit.toSize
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

/** A list such as `LazyColumn`, which has only the rows that can be seen, or a pager. */
private val SemanticsNode.isLazyList: Boolean get() = SemanticsActions.ScrollToIndex in config

private val SemanticsNode.lazyList: SemanticsNode? get() = parents.firstOrNull { it.isLazyList }

/** The texts, buttons and so on that are on the page now. A lazy list also keeps rows that are not. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.nodesNow(matcher: SemanticsMatcher, unmerged: Boolean = false): List<SemanticsNode> =
    onAllNodes(matcher, unmerged).fetchSemanticsNodes().filter { node ->
        generateSequence(node.layoutInfo) { it.parentInfo }.all { it.isPlaced }
    }

private const val MOST_STEPS = 200

/**
 * Calls [look] for the page as it is, and again after every half screen of each lazy list. Rows
 * that nobody has scrolled to do not exist yet, so a mistake in them would not be found. After
 * that, the lists are at their start.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.onEveryPartOfThePage(look: () -> Unit) {
    look()
    nodesNow(anyLazyList, unmerged = true).filter { it.lazyList == null }.forEach { walk(it.id, look) }
}

private val anyLazyList = SemanticsMatcher("is a lazy list") { it.isLazyList }

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.walk(id: Int, look: () -> Unit) {
    fun list() = nodesNow(anyLazyList, unmerged = true).firstOrNull { it.id == id }
    fun toStart() {
        runOnIdle { list()?.config[SemanticsActions.ScrollToIndex]?.action?.invoke(0) }
        waitForIdle()
    }
    list()?.let { if (it.parents.any { parent -> SemanticsActions.ScrollBy in parent.config && !parent.isLazyList }) scrollTo(id) }
    toStart()
    repeat(MOST_STEPS) {
        look()
        nodesNow(anyLazyList, unmerged = true).filter { it.lazyList?.id == id }.forEach { walk(it.id, look) }
        val now = list() ?: return
        val range = now.scrollRange
        if (range == null || range.value() >= range.maxValue()) return toStart()
        val across = SemanticsProperties.HorizontalScrollAxisRange in now.config
        val step = (if (across) now.size.width else now.size.height) / 2f
        runOnIdle { now.config[SemanticsActions.ScrollBy].action?.invoke(if (across) step else 0f, if (across) 0f else step) }
        waitForIdle()
    }
    error("A list has more than $MOST_STEPS half screens. Give the test fewer rows.")
}

private val SemanticsNode.scrollRange: ScrollAxisRange?
    get() = config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)
        ?: config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.scrollTo(id: Int) {
    // A node outside a scrolling parent cannot be scrolled to. It is checked where it is.
    try {
        onNode(SemanticsMatcher("has the id $id") { it.id == id }, useUnmergedTree = true).performScrollTo()
    } catch (_: AssertionError) {
    }
    waitForIdle()
}

/** The whole place of a text, also the part that a parent hides. */
private val SemanticsNode.place: Rect get() = Rect(positionInRoot, size.toSize())

/** Everything that is wrong with the text on the page, in words. Empty when all is well. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.textProblems(): List<String> = buildList {
    onEveryPartOfThePage {
        nodesNow(isText, unmerged = true).forEach { addAll(problemsOf(it.id, inList = it.lazyList != null)) }
    }
}.distinct()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.problemsOf(id: Int, inList: Boolean): List<String> = buildList {
    // In a lazy list, the text would move the rows that are still to be checked.
    if (!inList) {
        scrollTo(id)
        nodesNow(isText, unmerged = true).firstOrNull { it.id == id }
            ?.let { if (it.isInsideField) runOnIdle(it::scrollPageTo) }
        waitForIdle()
    }
    val all = nodesNow(isText, unmerged = true)
    val node = all.firstOrNull { it.id == id } ?: return@buildList
    if (node.isField) {
        node.layoutResult?.let { if (it.isWiderThan(node)) add("Typed text is partly hidden: ${node.typed}") }
        return@buildList
    }
    if (node.text.isBlank()) return@buildList
    val result = node.layoutResult ?: return@buildList

    if (result.isCutOff()) add("Cut off: ${node.text}")
    if ((0 until result.lineCount).any(result::isLineEllipsized)) add("Ends in dots: ${node.text}")
    result.splitWord()?.let { add("Word cut in two ($it): ${node.text}") }

    // Taller than the screen is fine when it scrolls, so compare the width, and the height
    // only up to what could be visible at all.
    val visible = node.boundsInRoot
    val root = onRootSize()
    // A row at the edge of a list is not finished yet. Half a screen later it is seen whole.
    val edge = node.lazyList?.boundsInRoot
    val rowsGoDown = node.lazyList?.config?.contains(SemanticsProperties.VerticalScrollAxisRange) == true
    val cutAcross = edge != null && !rowsGoDown && (node.place.left < edge.left || node.place.right > edge.right)
    val cutDown = edge != null && rowsGoDown && (node.place.top < edge.top || node.place.bottom > edge.bottom)
    val notYetSeen = (cutAcross || cutDown) && visible.isEmpty
    if (!cutAcross && !notYetSeen && visible.width < node.size.width - 1) add("Outside the screen: ${node.text}")
    if (!cutDown && !notYetSeen && visible.height < min(node.size.height.toFloat(), root.height / 3) - 1) {
        add("Hidden behind something: ${node.text}")
    }
    all.filter { it.id != node.id && !it.isField && it.text.isNotBlank() && it.boundsInRoot.overlapsMoreThanAPixel(visible) }
        .forEach { add("Overlap: ${node.text} / ${it.text}") }
}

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
fun ComposeUiTest.smallPressables(size: Dp = 48.dp): List<String> {
    val least = with(density) { size.toPx() } - 1
    val tooSmall = mutableSetOf<String>()
    onEveryPartOfThePage {
        nodesNow(isPressable).filter { it.size.width < least || it.size.height < least }
            .mapTo(tooSmall) { "${it.text}: ${it.size}" }
    }
    return tooSmall.map { "Smaller than $size: $it" }
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.assertPressablesAreAtLeast(size: Dp = 48.dp) {
    val problems = smallPressables(size)
    assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "\n"))
}
