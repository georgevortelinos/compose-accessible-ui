package example.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import example.library.theme.LibraryTheme
import example.library.theme.LibraryTypography
import example.library.theme.sizedLikeIos
import platform.UIKit.UIContentSizeCategoryAccessibilityExtraExtraExtraLarge
import platform.UIKit.UIContentSizeCategoryLarge
import platform.UIKit.UITraitCollection

/**
 * These tests have no view controller, so they cannot read the phone's setting. They ask iOS
 * for the sizes of a named setting instead, and use the scale that Compose has for it.
 */
actual abstract class ScreenTest actual constructor() {
    private var setting = UIContentSizeCategoryLarge
    private var composeScale = 1f
    private var size = DpSize(320.dp, 568.dp)

    actual fun useLargestText() {
        setting = UIContentSizeCategoryAccessibilityExtraExtraExtraLarge
        composeScale = 1.8f
    }

    actual fun useLandscape() {
        size = DpSize(568.dp, 320.dp)
    }

    @Composable
    actual fun Phone(colors: ColorScheme, content: @Composable () -> Unit) {
        val traits = UITraitCollection.traitCollectionWithPreferredContentSizeCategory(setting)
        CompositionLocalProvider(LocalDensity provides Density(1f, composeScale)) {
            LibraryTheme(colors, LibraryTypography.sizedLikeIos(traits, composeScale)) {
                Box(Modifier.size(size)) { content() }
            }
        }
    }
}
