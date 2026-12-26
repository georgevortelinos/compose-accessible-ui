package example.library

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/** What Compose does with Android's largest text setting. If this fails after an update, read text-size.md again. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 37])
class AndroidTextScaleTest {
    @Test
    fun largeTextGrowsLessThanSmallText() {
        RuntimeEnvironment.setFontScale(2f)
        val phone = Density(RuntimeEnvironment.getApplication())
        val sizes = listOf(12, 18, 24, 30).associateWith { with(phone) { it.sp.toDp().value } }
        assertEquals(mapOf(12 to 24f, 18 to 30f, 24 to 36f, 30 to 38f), sizes)
    }

    @Test
    fun aDensityMadeByHandGrowsTheSameWay() {
        val byHand = Density(density = 1f, fontScale = 2f)
        assertEquals(30f, with(byHand) { 18.sp.toDp().value })
    }
}
