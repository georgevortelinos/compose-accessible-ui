# Screen readers, touch, contrast and motion

Screen readers say a page one item at a time. People swipe to the next item, jump between headings, and double-tap to press. What they need: every item has a name, the names make sense without seeing the page, and they hear what has changed.

**[heard]** below means: read from what TalkBack 17 said on an Android 17 emulator and VoiceOver on an iOS 27 simulator, in English, with Compose 1.13.0. Other versions may use other words. Nobody has used the examples on a real phone, and no blind person has tried them.

Example: `WishPage.kt`, a list that also works when it is only heard. Checks: `SpokenChecks.kt`.

## Listen to the page

Do this for every new page. Four of the mistakes below were in this project's own code and passed all its tests: a message read before the title, errors and a button's name said twice, rows that were not called buttons. Listening showed them at once.

```bash
./listen-ios.sh <simulator id> wishes "Take off the list, Bread for Beginners"
```

```bash
./listen-android.py wishes "Take off the list, Bread for Beginners"
```

Both scripts in `examples/` walk through a page, press the named button, and print what was said:

```
  A Short History of Rain, Nadia Holm, 5 of 5 stars
  Take off the list, A Short History of Rain Button
press: 'It is off your list.'
next: 'Letters from the Harbour, Iris Calloway, 3 of 5 stars'
```

For another app, set `APP` (see the first lines of each script). The iPhone script uses Apple's `XCUIVoiceOverService`, new in Xcode 27 **[docs]** [Apple](https://developer.apple.com/documentation/xcuiautomation/xcuivoiceoverservice). The Android script reads TalkBack's log, which has to be switched on once in TalkBack's developer settings.

Turn the reader on **before** the app opens. When TalkBack was switched on later, it said the page title instead of "checked". **[heard]**

Read the output and ask: Do I know where I am? What each button does, without the lines around it? What just happened? Is anything said twice?

## Names

| Need | Do |
|---|---|
| Page title | `semantics { heading() }`, one for each page and each section |
| Texts that belong together | `semantics(mergeDescendants = true) {}` on their parent: "Bread for Beginners, Tomas Reed, 4 of 5 stars" is one stop instead of three |
| Picture with meaning | `contentDescription` that says what matters. Do not start with "picture of" |
| Decoration | `contentDescription = null`, or draw it with `Canvas` |
| Button with only an icon | `contentDescription` with the action. Without it, both readers say only "Button" **[heard]**. Better: a visible word |
| The same button in every row | The visible words, then what it is about: "Take off the list, Bread for Beginners" |
| Signs such as ★★★★☆, →, 3/5 | `contentDescription` in words: "4 of 5 stars" |

- **Put a button's description on the text or icon inside it, not on the button.** On the button, both readers said it twice: "Take off the list, Bread for Beginners, Take off the list". **[heard]** See `SecondButton` in `Parts.kt`.
- Start the description with the visible words. People who control the phone by voice say what they see. **[advice]**
- Descriptions are texts of the app: keep them in the string resources, so that they are translated.

## Kind and state

Material components already say what they are. For your own rows:

| Need | Do |
|---|---|
| A row that opens something | `clickable(role = Role.Button)`. Without a role TalkBack does not say "Button" |
| A row with a checkbox or switch | `toggleable(value, role = …)` on the row, `onCheckedChange = null` on the box |
| One of several | `selectable(selected, role = Role.RadioButton)`, and `selectableGroup()` on the parent |
| Something that opens and closes | `stateDescription = "Open"` or `"Closed"`. The semantics actions `expand` and `collapse` are heard only on Android |
| A slider | Its own row with `clearAndSetSemantics`: name, `stateDescription = "3 weeks"`, `progressBarRangeInfo`, `setProgress`. A description on Material's `Slider` became a second stop in TalkBack, and the value was "3.0". Give it `steps`: on iPhone one swipe moves by the range divided by `steps` **[source]**. Adjusting was heard only in TalkBack |
| Swipe or long press | The same action as a visible button, or in `customActions` |

The two readers differ. **[heard]**

| | TalkBack | VoiceOver |
|---|---|---|
| Ticked checkbox | "checked … Check box" | "Switch button, on" |
| Empty checkbox | only "Check box" | "Switch button, off" |
| Radio button | "Selected … Radio button, 2 of 3" | "selected … Button" |
| Radio button that is not chosen | "Not selected …" | only "Button" |
| Tab | "selected … Tab, 1 of 2" | "selected … Button" |
| Chosen only by colour | nothing | nothing |
| `onClickLabel = "open the book"` | "Double-tap to open the book" | "open the book" after the name |
| Link inside a text | read with the text | read with the text, then once more alone as "Button" |

So on iPhone nothing says "one of three". Write a question above the choices ("How long?"), marked as a heading. A `stateDescription` such as "Chosen" and "Not chosen" is said by both, but replaces the words that people know from other apps; use it only where the state is otherwise not heard.

## When something changes

- **Show a message only when the thing has happened, with `liveRegion = LiveRegionMode.Polite`.** Both readers said a text that appeared with it. **[heard]** See `News` in `Parts.kt`.
- **Never put `liveRegion` on a text that is there from the start.** Both readers said it before the title of the page. **[heard]** Show normal text first, and the live one in its place later.
- **A button that changes its own words says nothing.** "Borrow" became "Borrowed" in silence on both. **[heard]** Add a message.
- **Do not let the item disappear that was just pressed.** VoiceOver then started again at the top of the page; TalkBack went sometimes to the next item and sometimes to the top. **[heard]** Leave it in its place with a message and a way to undo it, as `WishPage.kt` does. Remove it when the page is left.
- If it has to go, move the focus yourself to a message near the list: `Modifier.focusRequester(it).focusable()`, then `requestFocus()`. Both readers followed; TalkBack said the message twice, because it was also a live region. **[heard]**
- **A new page or a dialog needs nothing extra.** Both readers moved to it: TalkBack said "Dialog" and its title, VoiceOver the title. **[heard]** When only the content of a page is exchanged, both went to its first item. Let that be the title, or a way back followed by the title.
- `paneTitle` is said by TalkBack, not by VoiceOver. **[heard]** Use the same words as in the heading.
- `LiveRegionMode.Assertive` behaves like `Polite` on iPhone **[source]**. Do not depend on interrupting.
- A message says what has happened, not what was pressed. If it failed, it says what to do. Do not write "just now" on a text that stays.

### Errors in a form

`isError = true` is enough when the message is part of the label. TalkBack said "Error: Invalid input. Edit box. Full name. Write your name, as on your identity card", and VoiceOver the label with the message. With `error(message)` as well, TalkBack said the message twice. **[heard]** After "Send", move the focus to the first wrong field: both readers said the message and then that field.

## Order

Readers go line by line, from left to right. In two columns this mixes them: "Left 1, Right 1, Left 2, Right 2". `isTraversalGroup = true` on each column gave the right order on both. **[heard]** A row whose texts are merged does not have the problem. Use `traversalIndex` only if this is not enough.

## Languages

A text in the language of the phone needs nothing. For a word in another language inside it, `SpanStyle(localeList = LocaleList("el"))` tells the voice which one. **[source]** Whether it sounds right was not checked.

## Touch

- At least 48 x 48 dp on Android **[docs]** [Android](https://developer.android.com/develop/ui/compose/accessibility/api-defaults) and 44 x 44 points as the default on iPhone **[docs]** [HIG](https://developer.apple.com/design/human-interface-guidelines/accessibility). Use 48 for both, and 56 for older people **[advice]**.
- Material enlarges the touch area of small controls without showing it. People aim at what they see, so make the visible part large as well.
- Leave space between controls; Apple suggests about 12 points around controls with a border **[docs]**.
- Make the whole row pressable, not only its checkbox.

## Contrast

- 4.5 for text, 3 for large text (24 px, or bold from about 18.5 px) and for borders and icons that are needed to understand or use the page. **[docs]** [WCAG 1.4.3](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html), [1.4.11](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html)
- Ignore the exception for large text: 4.5 everywhere is simpler and better for older eyes **[advice]**.
- A disabled button is hard to read and does not say why. Prefer an active button that explains what is missing.
- Do not lower contrast with `alpha`.

## Motion

- Compose animations finish at once when Android's animations are off, and when iPhone's Reduce Motion is on. **[source]** `WindowRecomposer.android.kt`, `FrameChoreographer.ios.kt`
- What is left to you: videos, animated pictures, content that moves on by itself, and anything driven by your own timer. Give these a pause button or stop them.
- Because an animation can end at once, never make it the only sign that something happened.
- Messages that people must read or act on must not disappear after a few seconds.
