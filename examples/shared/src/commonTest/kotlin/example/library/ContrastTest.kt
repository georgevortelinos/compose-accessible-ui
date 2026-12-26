package example.library

import androidx.compose.material3.ColorScheme
import example.library.theme.DarkColors
import example.library.theme.LightColors
import example.library.theme.contrast
import kotlin.test.Test
import kotlin.test.assertTrue

class ContrastTest {
    @Test
    fun light() = check(LightColors)

    @Test
    fun dark() = check(DarkColors)

    private fun check(colors: ColorScheme) = with(colors) {
        val text = mapOf(
            "text" to contrast(onBackground, background),
            "quiet text" to contrast(onSurfaceVariant, background),
            "main button" to contrast(onPrimary, primary),
            "news" to contrast(primary, background),
            "error" to contrast(error, background),
        )
        val shapes = mapOf("border" to contrast(outline, background))
        assertTrue(text.values.all { it >= 4.5f }, "Text needs 4.5: $text")
        assertTrue(shapes.values.all { it >= 3f }, "Borders need 3: $shapes")
    }
}
