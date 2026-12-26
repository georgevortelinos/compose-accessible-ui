package example.library.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import example.library.theme.Space

/** The main button may stay pinned while the screen is at least this many times as high as its text. */
private const val LINES_TO_PIN = 20

/**
 * A scrolling screen with one main [action].
 *
 * The action is pinned to the bottom while there is room. With very large text, in landscape or
 * with the keyboard open, a pinned button would cover most of the screen, so it then comes
 * after the content instead.
 *
 * @param afterAction less important actions. They come after the main one when it is not pinned, so
 *   that nobody has to scroll past them.
 * @param field the coloured top of the page. It goes to the edges and up behind the clock.
 * @param name what TalkBack says when the screen opens. VoiceOver does not use it (1.13.0).
 */
@Composable
fun ActionScreen(
    name: String,
    action: @Composable () -> Unit,
    afterAction: @Composable ColumnScope.() -> Unit = {},
    field: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val focus = LocalFocusManager.current
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .semantics { paneTitle = name }
            // iPhone's number keyboard has no key to close it. A tap beside the fields does it.
            .pointerInput(focus) { detectTapGestures { focus.clearFocus() } },
        color = MaterialTheme.colorScheme.background,
    ) {
        // The bottom is left out: content scrolls behind the home indicator instead of stopping above
        // an empty strip. The keyboard is not: it makes the page shorter, so fields stay visible.
        val aroundPage = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .imePadding()
        val belowLastItem = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
        if (field != null) StripBehindClock()
        BoxWithConstraints(aroundPage, Alignment.TopCenter) {
            val line = with(LocalDensity.current) {
                MaterialTheme.typography.labelLarge.fontSize.toDp()
            }
            val pinned = maxHeight >= line * LINES_TO_PIN
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .then(if (pinned) Modifier else belowLastItem),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (field != null) Field(field)
                    Column(readableWidth.padding(Space.screenEdge), Arrangement.spacedBy(Space.medium)) {
                        content()
                        if (!pinned) action()
                        afterAction()
                    }
                }
                if (pinned) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Box(belowLastItem.then(readableWidth).padding(Space.screenEdge, Space.small)) { action() }
                }
            }
        }
    }
}

private val readableWidth = Modifier.widthIn(max = Space.contentWidth).fillMaxWidth()

/** The colour is as wide as the screen, its text only as wide as the rest of the page. */
@Composable
private fun Field(content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(readableWidth.padding(Space.screenEdge), Arrangement.spacedBy(Space.medium), content = content)
        }
    }
}

/** Stays while the page scrolls, so that text never runs through the clock. */
@Composable
private fun StripBehindClock() {
    // Surface makes its direct children as large as itself, so the strip needs a box around it.
    Box {
        val top = Modifier.windowInsetsTopHeight(WindowInsets.safeDrawing)
        Box(top.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer))
    }
}
