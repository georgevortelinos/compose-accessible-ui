package example.library

import androidx.compose.runtime.Composable
import example.library.theme.Look
import example.library.theme.Poster

/** The base of the screen tests. On Android it sets the Robolectric test runner. */
expect abstract class ScreenTest() {
    /** Sets the largest text size of the phone. Call it before `runComposeUiTest`. */
    fun useLargestText()

    /** Turns the phone on its side. Call it before `runComposeUiTest`. */
    fun useLandscape()

    /** [content] in the theme of [look], with the text size that this phone would give it. */
    @Composable
    fun Phone(look: Look, dark: Boolean, content: @Composable () -> Unit)
}

@Composable
fun ScreenTest.LightPhone(content: @Composable () -> Unit) = Phone(Poster, dark = false, content)
