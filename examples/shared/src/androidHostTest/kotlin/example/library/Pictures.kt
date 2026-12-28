package example.library

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import example.library.home.EnglishHome
import example.library.home.GreekHome
import example.library.home.Home
import example.library.looks.Direction
import example.library.looks.EnglishLoans
import example.library.looks.LoansPage
import example.library.theme.Look
import example.library.theme.Poster
import java.io.File
import kotlin.test.Test
import org.robolectric.annotation.Config

/**
 * Not a check: it draws the pages into `shared/build/pictures`, so that the design can be looked
 * at in seconds, without a phone. The fonts are Android's.
 */
@OptIn(ExperimentalTestApi::class)
@Config(sdk = [37], qualifiers = "w411dp-h860dp-xhdpi")
class Pictures : ScreenTest() {

    private class Page(val name: String, val look: Look, val content: @Composable () -> Unit)

    private val pages = Direction.entries.map { Page("$it", it.look) { LoansPage(it, EnglishLoans) } } +
        Page("Book", Poster) { BookPage(EnglishBook) {} } +
        Page("Wishes", Poster) { WishPage(EnglishWishes) {} } +
        Page("App", Poster) { Home(EnglishHome) } +
        Page("AppGreek", Poster) { Home(GreekHome) }

    private fun drawAll(size: String) = runComposeUiTest {
        var page by mutableStateOf(pages.first())
        var dark by mutableStateOf(false)
        setContent { Phone(page.look, dark) { key(page) { page.content() } } }
        for (next in pages) for (inTheDark in listOf(false, true)) {
            page = next
            dark = inTheDark
            waitForIdle()
            val picture = drawing()
            val name = "${next.name}-$size" + if (inTheDark) "-dark" else ""
            check(!picture.isEmpty()) { "$name was not drawn" }
            val file = File("build/pictures/$name.png").apply { parentFile!!.mkdirs() }
            file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    /** Draws the view itself. `captureToImage` gave empty pictures when other tests had run before. */
    private fun ComposeUiTest.drawing(): Bitmap {
        val view = (onRoot().fetchSemanticsNode().root as ViewRootForTest).view
        return runOnIdle {
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
    }

    /** One colour from top to bottom, through the middle of the screen and near its edge. */
    private fun Bitmap.isEmpty(): Boolean =
        (0 until height step 4).all { getPixel(width / 2, it) == getPixel(0, 0) && getPixel(60, it) == getPixel(0, 0) }

    @Test
    fun normal() = drawAll("normal")

    @Test
    fun largest() {
        useLargestText()
        drawAll("largest")
    }
}
