package example.library

import androidx.compose.ui.text.TextStyle
import example.library.theme.LibraryTypography
import example.library.theme.sizedLikeIos
import platform.UIKit.UIContentSizeCategoryAccessibilityExtraExtraExtraLarge
import platform.UIKit.UIContentSizeCategoryLarge
import platform.UIKit.UITraitCollection
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

/** The size on screen, in points, of an 18 sp body text and a 34 sp title. */
class IosTextScaleTest {
    private fun sizes(setting: String?, composeScale: Float): List<Int> {
        val traits = UITraitCollection.traitCollectionWithPreferredContentSizeCategory(setting!!)
        val typography = LibraryTypography.sizedLikeIos(traits, composeScale)
        fun TextStyle.onScreen() = (fontSize.value * composeScale).roundToInt()
        return listOf(typography.bodyLarge.onScreen(), typography.headlineLarge.onScreen())
    }

    @Test
    fun nothingChangesAtTheDefaultSetting() =
        assertEquals(listOf(18, 34), sizes(UIContentSizeCategoryLarge, 1f))

    @Test
    fun theLargestSettingIsAsLargeAsAppleMakesIt() =
        assertEquals(listOf(51, 58), sizes(UIContentSizeCategoryAccessibilityExtraExtraExtraLarge, 1.8f))
}
