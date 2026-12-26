package example.library

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import example.library.theme.LightColors

/** The base of the screen tests. On Android it sets the Robolectric test runner. */
expect abstract class ScreenTest() {
    /** Sets the largest text size of the phone. Call it before `runComposeUiTest`. */
    fun useLargestText()

    /** Turns the phone on its side. Call it before `runComposeUiTest`. */
    fun useLandscape()

    /** [content] in the app's theme, with the text size that this phone would give it. */
    @Composable
    fun Phone(colors: ColorScheme, content: @Composable () -> Unit)
}

@Composable
fun ScreenTest.LightPhone(content: @Composable () -> Unit) = Phone(LightColors, content)
