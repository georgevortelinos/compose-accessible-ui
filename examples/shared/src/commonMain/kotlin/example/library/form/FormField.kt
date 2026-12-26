package example.library.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import example.library.Words
import example.library.theme.Space

/**
 * One question of a form. [problem] says what is wrong with an answer in words that tell people
 * how to repair it, or returns null.
 */
@Stable
class Question(
    val kind: FieldKind,
    val answer: TextFieldState,
    checked: MutableState<Boolean>,
    private val problem: (String) -> String?,
) {
    internal val focus = FocusRequester()
    internal val wholeField = BringIntoViewRequester()
    private var checked by checked

    /**
     * Null until [check] is called, so nobody is corrected while still typing the first time.
     * After that it follows the answer, and disappears as soon as the answer is right.
     */
    val error: String? get() = if (checked) problem(answer.text.toString()) else null

    fun check(): Boolean {
        checked = true
        return error == null
    }

    /** Moves the person here, and shows the label and the error, not only the line with the cursor. */
    suspend fun show() {
        focus.requestFocus()
        wholeField.bringIntoView()
    }
}

/**
 * A text field for a form.
 *
 * The label is above the field: it stays visible while typing, and can take as many lines as it
 * needs. Help and errors are there too, because the keyboard covers what is below the field. A long answer wraps, because at the largest text a single line shows only ten letters or so.
 */
@Composable
fun FormField(
    question: Question,
    label: String,
    next: String,
    help: String? = null,
    showPassword: Boolean = false,
    last: Boolean = false,
    onDone: () -> Unit = {},
) {
    val focus = LocalFocusManager.current
    val error = question.error
    val kind = question.kind
    val modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = Space.control)
        .bringIntoViewRequester(question.wholeField)
        .focusRequester(question.focus)
        .leaveWithKeys(focus, onEnter = if (last) onDone else null)
        .semantics {
            contentType = kind.contentType
            // Material says only "Invalid input".
            if (error != null) error(error)
        }
    val keyboard = KeyboardOptions(
        capitalization = kind.capitals,
        autoCorrectEnabled = false,
        keyboardType = kind.keyboard,
        imeAction = if (last) ImeAction.Done else ImeAction.Next,
        platformImeOptions = kind.platformOptions(next) { focus.moveFocus(FocusDirection.Next) },
    )
    val top: @Composable TextFieldLabelScope.() -> Unit = {
        val colors = MaterialTheme.colorScheme
        val message = error ?: help
        Column {
            Words(label, MaterialTheme.typography.labelLarge, color = colors.onSurface)
            if (message != null) {
                val color = if (error == null) colors.onSurfaceVariant else colors.error
                Words(message, MaterialTheme.typography.bodyMedium, color = color)
            }
        }
    }
    // "Next" goes to the next field by itself. The last field closes the keyboard and sends the form.
    val keyboardAction = { default: () -> Unit ->
        default()
        if (last) onDone()
    }

    if (kind == FieldKind.NewPassword) {
        OutlinedSecureTextField(
            state = question.answer,
            modifier = if (showPassword) modifier else modifier.hidePasswordFromVoiceOver(question.answer.text.length),
            textStyle = MaterialTheme.typography.bodyLarge,
            labelPosition = TextFieldLabelPosition.Above(),
            label = top,
            isError = error != null,
            textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.System,
            keyboardOptions = keyboard,
            onKeyboardAction = keyboardAction,
        )
    } else {
        OutlinedTextField(
            state = question.answer,
            modifier = modifier,
            textStyle = MaterialTheme.typography.bodyLarge,
            labelPosition = TextFieldLabelPosition.Above(),
            label = top,
            isError = error != null,
            inputTransformation = NoLineBreaks,
            keyboardOptions = keyboard,
            onKeyboardAction = keyboardAction,
            lineLimits = TextFieldLineLimits.MultiLine(),
        )
    }
}

/**
 * On a real keyboard, a field that may wrap keeps Tab and Enter for itself, and nobody gets out of
 * it. Here Tab moves on, Shift+Tab goes back, and Enter does what "Next" or "Done" does.
 */
private fun Modifier.leaveWithKeys(focus: FocusManager, onEnter: (() -> Unit)?): Modifier =
    onPreviewKeyEvent { event ->
        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
        val handled = enter || event.key == Key.Tab
        if (handled && event.type == KeyEventType.KeyDown) {
            when {
                enter && onEnter != null -> onEnter()
                event.isShiftPressed && !enter -> focus.moveFocus(FocusDirection.Previous)
                else -> focus.moveFocus(FocusDirection.Next)
            }
        }
        handled
    }

/** The answer may wrap, but it is still one line of text, also when someone pastes several. */
private val NoLineBreaks = InputTransformation {
    val text = asCharSequence()
    for (index in text.length - 1 downTo 0) if (text[index] == '\n') replace(index, index + 1, "")
}
