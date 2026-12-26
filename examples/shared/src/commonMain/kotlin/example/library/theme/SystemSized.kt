package example.library.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable

/**
 * [typography] as large as the phone's text size setting asks for.
 *
 * Android needs nothing: Compose already follows its setting. On iPhone, Compose 1.13.0 stops at
 * 1.8 times, so 18 sp becomes 32 points. Apple's own scaling makes it 51. This closes that gap.
 */
@Composable
expect fun systemSized(typography: Typography): Typography
