package example.library.form

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PlatformImeOptions

@Composable
actual fun FieldKind.platformOptions(next: String, onNext: () -> Unit): PlatformImeOptions? = null

actual fun Modifier.hidePasswordFromVoiceOver(length: Int): Modifier = this
