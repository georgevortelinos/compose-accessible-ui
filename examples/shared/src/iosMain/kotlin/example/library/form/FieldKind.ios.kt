package example.library.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.PlatformImeOptions
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIAction
import platform.UIKit.UIBarButtonItem
import platform.UIKit.UIBarButtonSystemItem
import platform.UIKit.UITextContentTypeEmailAddress
import platform.UIKit.UITextContentTypeName
import platform.UIKit.UITextContentTypeNewPassword
import platform.UIKit.UITextContentTypeTelephoneNumber
import platform.UIKit.UIToolbar

@OptIn(ExperimentalComposeUiApi::class, ExperimentalForeignApi::class)
@Composable
actual fun FieldKind.platformOptions(next: String, onNext: () -> Unit): PlatformImeOptions? {
    val currentOnNext by rememberUpdatedState(onNext)
    // Remembered, because new options would make iOS load the keyboard again.
    return remember(this, next) {
        PlatformImeOptions {
            textContentType(
                when (this@platformOptions) {
                    FieldKind.Name -> UITextContentTypeName
                    FieldKind.Email -> UITextContentTypeEmailAddress
                    FieldKind.Phone -> UITextContentTypeTelephoneNumber
                    FieldKind.NewPassword -> UITextContentTypeNewPassword
                },
            )
            if (this@platformOptions == FieldKind.Phone) inputAccessoryView(toolbar(next) { currentOnNext() })
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun toolbar(title: String, onClick: () -> Unit) = UIToolbar().apply {
    val space = UIBarButtonItem(UIBarButtonSystemItem.UIBarButtonSystemItemFlexibleSpace, target = null, action = null)
    val action = UIAction.actionWithTitle(title, image = null, identifier = null) { onClick() }
    setItems(listOf(space, UIBarButtonItem(primaryAction = action)))
    sizeToFit()
}

/** On iOS a state description takes the place of the typed text. */
actual fun Modifier.hidePasswordFromVoiceOver(length: Int): Modifier =
    if (length == 0) this else semantics { stateDescription = "\u2022".repeat(length) }
