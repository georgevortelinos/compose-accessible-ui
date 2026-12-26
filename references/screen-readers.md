# Screen readers, touch, contrast and motion

Marked facts apply to 1.13.0. The example's order and names were read with the iPhone simulator's accessibility tree. It was **not** tried with TalkBack or VoiceOver speaking.

## Semantics

Material components already say what they are. Add only what is missing.

| Need | Do |
|---|---|
| Page title | `semantics { heading() }`. People jump between headings |
| Label and value belong together | `semantics(mergeDescendants = true) {}` on their parent |
| A row with a checkbox | `toggleable(value, role = Role.Checkbox, …)` on the row, `onCheckedChange = null` on the box |
| One of several | `selectable(selected, role = Role.RadioButton, …)`, and `selectableGroup()` on the parent |
| Picture with meaning | `contentDescription` that says what matters. Do not start with "picture of" |
| Decoration | `contentDescription = null`, or draw it with `Canvas` |
| Icon button | `contentDescription` with the action: "Remove from list". Better: a visible word |
| News after an action | `liveRegion = LiveRegionMode.Polite` on a text that is already there, then change its text |
| State that is only visible | `stateDescription`, in the app's language |
| Swipe or long press | The same action in `customActions`, or as a visible button |

Write descriptions in string resources, so that they are translated.

A message such as "Borrowed" appears when the action has worked, not when the button is pressed. If it fails, say what happened and what to do in the same place. Do not write "just now" on a text that stays.

### iPhone differences **[source]**

- `LiveRegionMode.Assertive` behaves like `Polite`. Do not depend on interrupting.
- `paneTitle` is not used. Give each page a heading, and do not expect VoiceOver to say the page name by itself.
- `Role.Checkbox` and `Role.RadioButton` have no trait of their own. The checked or selected state is passed on.
- `testTag` becomes `accessibilityIdentifier` **[docs]**.

### Order

Readers follow the layout. If the visual order is right, the spoken order usually is. Use `isTraversalGroup` and `traversalIndex` only for a real problem, and try the result on both platforms.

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
