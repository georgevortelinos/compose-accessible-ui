# Forms and the keyboard

Example: `CardPage.kt`, with its parts in `form/`. **[ran]** in tests on both platforms, and by hand with the on-screen keyboard at the largest text on an iPhone simulator and an Android emulator. Checked with 1.13.0. Not tried on real phones, or with TalkBack and VoiceOver speaking.

The keyboard takes about a third to half of the screen. At the largest text, what is left holds one field. So one rule decides most of this page: **a person must see the question, what is wrong with the answer, and what they type, at the same time.**

## The field

- **Label above the field, always visible.** `labelPosition = TextFieldLabelPosition.Above()`. A label inside the field or a placeholder disappears when typing starts, and has room for one short line only.
- **Help and errors between the label and the field**, not in `supportingText`. That is below the field, where the keyboard covers it. **[ran]** `FormField.kt` puts them in the label slot, so screen readers read them with the field.
- **Let long answers wrap.** A `SingleLine` field shows about ten letters at the largest iPhone text, and nobody can check an email address through that. Use `TextFieldLineLimits.MultiLine()` and take out line breaks with an `InputTransformation`. The keyboard still shows "Next" when `imeAction` is set. **[ran]**
- **A wrapping field keeps Tab and Enter of a real keyboard for itself**, and people cannot get out. `leaveWithKeys` in `FormField.kt` fixes this. **[ran]**
- Say in words which answers may stay empty. Do not explain a star.
- Ask for less. Every field costs a full screen at the largest text.
- No two fields side by side.

## Errors

- Check when the form is sent, not while someone types the first answer. After that, let the error disappear as soon as the answer is right. **[advice]**
- Check all fields at once, then move to the first wrong one: `requestFocus()`, then `bringIntoView()` for the whole field. Focus alone only shows the line with the cursor. **[ran]**
- Say how to repair it: "Write the whole address, for example anna@mail.org", not "Invalid email". Text, not only a red border.
- `isError = true` makes TalkBack say only a general "Error: Invalid input", and VoiceOver nothing. So the message has to be inside the field's label, where both read it. Do not add `semantics { error(message) }` as well: TalkBack then said it twice. **[heard]**, see `screen-readers.md`
- Keep the button active. A grey button does not say what is missing.
- Keep the answers and the errors when the phone is turned: `rememberTextFieldState()`, and `rememberSaveable` for the rest. `rememberTextFieldState()` puts a password into the saved state as well. If your app must not do that, use `remember { TextFieldState() }` for it, and people type it again.

## After sending

Replace the form with the result, or go to a new page. When the form is sent with the keyboard, a message next to the button is out of sight. **[ran]** If sending can fail, stay on the form, keep every answer and say what to do.

## Keyboard and suggestions

Set these for every field. Typing is slow for many people, and suggestions save most of it.

| Field | `keyboardType` | `contentType` | iOS `textContentType` |
|---|---|---|---|
| Name | `Text`, capitals `Words` | `PersonFullName` | `UITextContentTypeName` |
| Email | `Email` | `EmailAddress` | `UITextContentTypeEmailAddress` |
| Phone | `Phone` | `PhoneNumber` | `UITextContentTypeTelephoneNumber` |
| New password | `Password` | `NewPassword` | `UITextContentTypeNewPassword` |
| Code from a message | `Number` | `SmsOtpCode` | `UITextContentTypeOneTimeCode` |

- **`contentType` does nothing on iOS** in 1.13.0 **[source]**. Set it again with `PlatformImeOptions { textContentType(…) }`. See `FieldKind.ios.kt`. JetBrains says that saving logins on iOS works only partly in 1.13.0. **[docs]** [iOS text input](https://kotlinlang.org/docs/multiplatform/compose-ios-text-input.html)
- `ImeAction.Next` on every field, `Done` on the last. "Next" moves on by itself. **[ran]**
- Turn off `autoCorrectEnabled` for names, addresses and codes.
- The last row of the table is not in the example. The example was not tried with saved names or passwords on either platform.

## iPhone traps

- **The page moves twice.** `imePadding()` makes room for the keyboard, and Compose also moves the whole view. The label then ends up behind the clock, with an empty gap below the field. Set `onFocusBehavior = OnFocusBehavior.DoNothing` in `ComposeUIViewController(configure = { … })`. **[ran]** Do this only when every page with a field makes room itself.
- **The number and phone keyboards have no "Next" or "Done" key**, and nothing closes them. `FieldKind.ios.kt` adds Apple's own toolbar with a button. **[ran]** Its text does not grow with the text size.
- **A hidden password reaches VoiceOver as plain text.** Compose passes on what was typed, also from `SecureTextField`. **[ran]** in the accessibility tree. `hidePasswordFromVoiceOver` puts dots there instead.
- Do not add a `contentDescription` to a field. The label is already read, and would be read twice. **[ran]**

## Passwords

- Offer "Show the password" as a row with a checkbox below the field. An eye inside the field takes the room of three letters at the largest text.
- Allow paste and password managers.
- Say the rules before typing, not after the first mistake.

## Crash to know

`TextStyle`s with a line height in `em` crash in a Material field with a label: "Cannot perform operation for Em and Sp". Material blends `bodyLarge` with `bodySmall`, and a style that you did not set still uses `sp`. Set both in the same unit. **[ran]**

## Tests

`CardPageTest.kt` shows them: go through the form with `performImeAction()`, send it empty and expect every message, type a long email and expect that all of it is visible, do it all with little room. `assertTextIsReadable()` also reports typed text that is partly hidden.

`performScrollTo()` on a label or help text stops at the field, because a wrapping field can scroll too. **[ran]** `TextChecks.kt` scrolls the page instead.

Tests have no keyboard. Look once by hand on both platforms, at the largest text, with the on-screen keyboard:

- [ ] Every field: label, error and typed text visible above the keyboard
- [ ] From the first field to the end with only the keyboard's own button
- [ ] Send it empty, repair it, send it
- [ ] Turn the phone in the middle: answers and errors are still there
