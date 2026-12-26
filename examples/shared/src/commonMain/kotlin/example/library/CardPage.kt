package example.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import example.library.form.FieldKind
import example.library.form.FormField
import example.library.form.Question
import example.library.layout.ActionScreen
import example.library.theme.Space
import kotlinx.coroutines.launch

/** A form that can be filled in at the largest text size, with the keyboard open. */
@Composable
fun CardPage(text: CardText, onBack: () -> Unit) {
    val name = rememberQuestion(FieldKind.Name) { if (it.isBlank()) text.nameMissing else null }
    val email = rememberQuestion(FieldKind.Email) { if (looksLikeEmail(it)) null else text.emailWrong }
    val phone = rememberQuestion(FieldKind.Phone) { null }
    val password = rememberQuestion(FieldKind.NewPassword) { if (it.length < 8) text.passwordShort else null }
    val questions = listOf(name, email, phone, password)

    var showPassword by rememberSaveable { mutableStateOf(false) }
    var problems by rememberSaveable { mutableStateOf(false) }
    var sent by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun send() {
        // Check all of them, so that nobody repairs one answer only to hear about the next.
        val wrong = questions.filterNot { it.check() }
        problems = wrong.isNotEmpty()
        if (problems) scope.launch { wrong.first().show() } else sent = true
    }

    // The result replaces the form. A message next to the button would be out of sight when the
    // form is sent from the keyboard. It also closes the keyboard.
    if (sent) {
        CardIsReady(text, onBack)
        return
    }

    ActionScreen(
        name = text.title,
        action = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.small)) {
                if (problems) News(text.problems)
                // Always enabled: a grey button does not say what is missing.
                MainButton(text.send, ::send)
            }
        },
    ) {
        BackButton(text.back, onBack)
        Words(text.title, MaterialTheme.typography.headlineLarge, Modifier.semantics { heading() })
        Words(text.intro, MaterialTheme.typography.bodyLarge)
        FormField(name, text.name, text.next)
        FormField(email, text.email, text.next, text.emailHelp)
        FormField(phone, text.phone, text.next)
        FormField(password, text.password, text.next, text.passwordHelp, showPassword, last = true, onDone = ::send)
        Tick(text.showPassword, showPassword) { showPassword = it }
    }
}

@Composable
private fun CardIsReady(text: CardText, onBack: () -> Unit) {
    ActionScreen(name = text.sent, action = { MainButton(text.back, onBack) }) {
        Words(text.sent, MaterialTheme.typography.headlineLarge, Modifier.semantics { heading() })
        Words(text.sentHelp, MaterialTheme.typography.bodyLarge)
    }
}

/** The answer and the error both survive when the phone is turned. */
@Composable
private fun rememberQuestion(kind: FieldKind, problem: (String) -> String?): Question {
    val answer = rememberTextFieldState()
    val checked = rememberSaveable { mutableStateOf(false) }
    return remember(answer, checked) { Question(kind, answer, checked, problem) }
}

/** Only catches slips. Whether an address exists shows when the first message arrives. */
private fun looksLikeEmail(text: String): Boolean =
    Regex("""\S+@\S+\.\S+""").matches(text.trim())
