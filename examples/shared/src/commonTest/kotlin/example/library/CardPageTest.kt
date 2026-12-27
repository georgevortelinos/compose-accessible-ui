package example.library

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val LONG_EMAIL = "alexandra.papadopoulou@example.org"

@OptIn(ExperimentalTestApi::class)
class CardPageTest : ScreenTest() {

    private fun test(text: CardText = EnglishCard, check: ComposeUiTest.() -> Unit) = runComposeUiTest {
        setContent { LightPhone { CardPage(text) {} } }
        check()
    }

    private fun ComposeUiTest.field(index: Int): SemanticsNodeInteraction = onAllNodes(hasSetTextAction())[index]
    private fun ComposeUiTest.name() = field(0)
    private fun ComposeUiTest.email() = field(1)
    private fun ComposeUiTest.phone() = field(2)
    private fun ComposeUiTest.password() = field(3)

    /** The message under the label, when the field is also marked as wrong for screen readers. */
    private fun SemanticsNodeInteraction.error(): String? = fetchSemanticsNode().config.let {
        if (SemanticsProperties.Error in it) it[SemanticsProperties.Text].last().text else null
    }

    /** The button and its message are either pinned, and visible, or somewhere on the page. */
    private fun ComposeUiTest.reach(text: String) = onNodeWithText(text).apply {
        if (!isDisplayed()) performScrollTo()
    }

    private fun ComposeUiTest.send(text: CardText = EnglishCard) {
        reach(text.send).performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.fillIn() {
        name().performTextInput("Anna")
        email().performTextInput(LONG_EMAIL)
        password().performTextInput("lighthouse")
    }

    @Test
    fun emptyFormIsReadableAtTheDefaultSize() = test { assertTextIsReadable() }

    @Test
    fun greekFormWithAnswersAndErrorsIsReadableAtTheLargestSize() {
        useLargestText()
        test(GreekCard) {
            assertTextIsReadable()
            email().performTextInput(LONG_EMAIL)
            send(GreekCard)
            assertTextIsReadable()
        }
    }

    @Test
    fun aLongAnswerIsVisibleAsAWholeAtTheLargestSize() {
        useLargestText()
        test {
            email().performTextInput(LONG_EMAIL)
            val results = mutableListOf<TextLayoutResult>()
            email().fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!(results)
            assertTrue(results.single().lineCount > 1)
            assertTextIsReadable()
        }
    }

    @Test
    fun nobodyIsCorrectedWhileStillTyping() = test {
        email().performTextInput("an")
        assertNull(email().error())
    }

    @Test
    fun sendingShowsEveryErrorAndGoesToTheFirst() {
        useLargestText()
        test {
            send()
            assertEquals(EnglishCard.nameMissing, name().error())
            assertEquals(EnglishCard.emailWrong, email().error())
            assertNull(phone().error())
            assertEquals(EnglishCard.passwordShort, password().error())
            name().assertIsFocused()
            onNodeWithText(EnglishCard.name, useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    fun anErrorDisappearsWhenTheAnswerIsRight() = test {
        send()
        email().performTextReplacement(LONG_EMAIL)
        assertNull(email().error())
        assertEquals(EnglishCard.nameMissing, name().error())
    }

    @Test
    fun theKeyboardLeadsThroughTheFormAndSendsIt() = test {
        fillIn()
        name().performClick()
        name().performImeAction()
        email().assertIsFocused().performImeAction()
        phone().assertIsFocused().performImeAction()
        password().assertIsFocused().performImeAction()
        onNodeWithText(EnglishCard.sent).assertIsDisplayed()
    }

    @Test
    fun enterOnARealKeyboardAlsoGoesOn() = test {
        fillIn()
        name().performClick()
        name().performKeyInput { pressKey(Key.Enter) }
        email().assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        phone().assertIsFocused().performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        email().assertIsFocused()
        password().performClick()
        password().performKeyInput { pressKey(Key.Enter) }
        onNodeWithText(EnglishCard.sent).assertIsDisplayed()
    }

    @Test
    fun aTapBesideTheFieldsClosesTheKeyboard() = test {
        phone().performScrollTo().performClick().assertIsFocused()
        onNodeWithText(EnglishCard.title).performClick()
        phone().assertIsNotFocused()
    }

    @Test
    fun pastedLineBreaksAreRemoved() = test {
        email().performTextInput("anna@\nmail.org\n")
        assertEquals("anna@mail.org", email().fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
    }

    /** About what a large keyboard leaves free on a small phone. */
    @Test
    fun aPersonCanFillInTheFormWithLittleRoomAtTheLargestSize() {
        useLargestText()
        useLandscape()
        test(GreekCard) {
            fillIn()
            send(GreekCard)
            onNodeWithText(GreekCard.sent).assertIsDisplayed()
            assertTextIsReadable()
        }
    }

    @Test
    fun everythingThatCanBePressedIsLargeEnough() = test { assertPressablesAreAtLeast() }

    @Test
    fun theCheckFindsTypedTextThatIsPartlyHidden() {
        useLargestText()
        runComposeUiTest {
            setContent { LightPhone { SingleLineField(LONG_EMAIL) } }
            assertTrue(textProblems().any { "partly hidden" in it })
        }
    }
}

@Composable
private fun SingleLineField(text: String) =
    OutlinedTextField(
        rememberTextFieldState(text),
        textStyle = MaterialTheme.typography.bodyLarge,
        lineLimits = TextFieldLineLimits.SingleLine,
    )
