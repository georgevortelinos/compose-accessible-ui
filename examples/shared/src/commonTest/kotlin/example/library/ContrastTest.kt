package example.library

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import example.library.looks.Direction
import example.library.theme.BookCovers
import example.library.theme.contrast
import kotlin.test.Test
import kotlin.test.assertTrue

class ContrastTest {
    @Test
    fun light() = Direction.entries.forEach { check("$it light", it.look.light) }

    @Test
    fun dark() = Direction.entries.forEach { check("$it dark", it.look.dark) }

    @Test
    fun bookCovers() = BookCovers.forEach { assertTrue(contrast(Color.White, it) >= 4.5f, "$it") }

    private fun check(name: String, colors: ColorScheme) = with(colors) {
        val text = mapOf(
            "text" to contrast(onBackground, background),
            "quiet text" to contrast(onSurfaceVariant, background),
            "main button" to contrast(onPrimary, primary),
            "news" to contrast(primary, background),
            "field" to contrast(onPrimaryContainer, primaryContainer),
            "error" to contrast(error, background),
            "menus and dialogs" to contrast(onSurface, surfaceContainerHigh),
            "quiet text on them" to contrast(onSurfaceVariant, surfaceContainerHighest),
            "selected chip" to contrast(onSecondaryContainer, secondaryContainer),
            "snackbar" to contrast(inverseOnSurface, inverseSurface),
            "snackbar button" to contrast(inversePrimary, inverseSurface),
        )
        val shapes = mapOf("border" to contrast(outline, background))
        assertTrue(text.values.all { it >= 4.5f }, "$name: text needs 4.5: $text")
        assertTrue(shapes.values.all { it >= 3f }, "$name: borders need 3: $shapes")
    }
}
