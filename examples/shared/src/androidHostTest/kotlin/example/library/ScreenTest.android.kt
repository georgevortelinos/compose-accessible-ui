package example.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import example.library.theme.LibraryTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * An old Android and a new one. Below 26 Robolectric cannot measure text with real fonts, so a test
 * there would pass without proving anything about text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE) // real fonts, see above
@Config(sdk = [26, 37], qualifiers = "w320dp-h568dp-xhdpi")
actual abstract class ScreenTest actual constructor() {
    actual fun useLargestText() = RuntimeEnvironment.setFontScale(2f)

    actual fun useLandscape() = RuntimeEnvironment.setQualifiers("+w568dp-h320dp-land")

    @Composable
    actual fun Phone(colors: ColorScheme, content: @Composable () -> Unit) =
        LibraryTheme(colors) { Box(Modifier.fillMaxSize()) { content() } }
}
