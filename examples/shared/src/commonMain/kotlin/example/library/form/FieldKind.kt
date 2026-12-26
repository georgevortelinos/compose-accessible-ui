package example.library.form

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PlatformImeOptions

/** What a field asks for. The keyboard and the phone's own suggestions both follow from it. */
enum class FieldKind(
    val keyboard: KeyboardType,
    val contentType: ContentType,
    val capitals: KeyboardCapitalization = KeyboardCapitalization.None,
) {
    Name(KeyboardType.Text, ContentType.PersonFullName, KeyboardCapitalization.Words),
    Email(KeyboardType.Email, ContentType.EmailAddress),
    Phone(KeyboardType.Phone, ContentType.PhoneNumber),
    NewPassword(KeyboardType.Password, ContentType.NewPassword),
}

/**
 * What iPhone needs on top of the shared options. Android needs nothing.
 *
 * - The content type again: Compose 1.13.0 does not pass `contentType` on to iOS.
 * - A button named [next] above the phone keyboard, which has no key to go on or to close it.
 */
@Composable
expect fun FieldKind.platformOptions(next: String, onNext: () -> Unit): PlatformImeOptions?

/**
 * Keeps a hidden password out of what iPhone gives to VoiceOver, as Apple's own field does. Compose
 * 1.13.0 passes it on as plain text. Android marks the field as a password, and needs nothing.
 */
expect fun Modifier.hidePasswordFromVoiceOver(length: Int): Modifier
