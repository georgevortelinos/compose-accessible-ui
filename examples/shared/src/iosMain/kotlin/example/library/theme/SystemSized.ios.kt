package example.library.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.unit.sp
import platform.UIKit.UIFontMetrics
import platform.UIKit.UIFontTextStyle
import platform.UIKit.UIFontTextStyleBody
import platform.UIKit.UIFontTextStyleLargeTitle
import platform.UIKit.UIFontTextStyleTitle2
import platform.UIKit.UITraitCollection

@Composable
actual fun systemSized(typography: Typography): Typography {
    val traits = LocalUIViewController.current.traitCollection
    // Compose updates this when the person changes the setting, which also refreshes the sizes.
    val fontScale = LocalDensity.current.fontScale
    return remember(typography, fontScale) { typography.sizedLikeIos(traits, fontScale) }
}

/**
 * Asks iOS how large each style should be, then divides by [fontScale], because Compose
 * multiplies by it again. List here every style that the app uses.
 */
internal fun Typography.sizedLikeIos(traits: UITraitCollection, fontScale: Float): Typography {
    fun TextStyle.like(iosStyle: UIFontTextStyle): TextStyle {
        val size = UIFontMetrics.metricsForTextStyle(iosStyle)
            .scaledValueForValue(fontSize.value.toDouble(), compatibleWithTraitCollection = traits)
        return copy(fontSize = (size / fontScale).sp)
    }
    return copy(
        displayLarge = displayLarge.like(UIFontTextStyleLargeTitle),
        headlineLarge = headlineLarge.like(UIFontTextStyleLargeTitle),
        titleLarge = titleLarge.like(UIFontTextStyleTitle2),
        bodyLarge = bodyLarge.like(UIFontTextStyleBody),
        labelLarge = labelLarge.like(UIFontTextStyleBody),
        bodyMedium = bodyMedium.like(UIFontTextStyleBody),
        bodySmall = bodySmall.like(UIFontTextStyleBody),
    )
}
