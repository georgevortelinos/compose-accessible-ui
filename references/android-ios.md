# Android and iPhone differences

| Topic | Android | iPhone |
|---|---|---|
| Largest text | 200 %, large text grows less **[docs]** | Compose stops at 1.8 times **[source]**. See `text-size.md` |
| Bold text setting | Part of the system | Adds 200 to the font weight, read once when the app starts **[source]** |
| Back | System gesture or button | Swipe from the edge, handled by Compose **[docs]**. No button, so show one |
| Hyphenation | `Hyphens.Auto` works | Not used **[source]** |
| Default font | The phone's, usually Roboto | San Francisco. Widths differ, so test both |
| Page name for screen readers | `paneTitle` | Not used **[source]** |

## Insets

- Apps that target Android 15 draw behind the system bars. For those that target 16, opting out no longer works. **[docs]** [Android 16](https://developer.android.com/about/versions/16/behavior-changes-16) On iPhone, the SwiftUI side needs `.ignoresSafeArea()` so that Compose gets the whole screen.
- In shared code, use `WindowInsets.safeDrawing`. It covers bars, cutouts and the keyboard.
- `Modifier.safeDrawingPadding()` around a scrolling page is the simple version, but leaves an empty strip at the bottom that cuts off the text. Better: top and sides around the page, the bottom inside the scrolling content, the keyboard around the page again. `ActionScreen.kt` does this. **[ran]**
- Use these modifiers once, at the page. Material's `Scaffold` handles insets too; do not add them twice.

## Keyboard

- `imePadding()` makes the page shorter, and scrolling then brings the focused field into view.
- By default, Compose on iOS also moves the view itself so that the focused field is above the keyboard (`OnFocusBehavior.FocusableAboveKeyboard`) **[source]**. Together with `imePadding()` the page can move twice. If it does, set `onFocusBehavior = OnFocusBehavior.DoNothing` in `ComposeUIViewController(configure = { … })`. The example has no text field, so this was not tried in it.
- Check with a real keyboard on both platforms. The space left at the largest text is small.

## Back

- Use the navigation library's back handling. For your own cases, `NavigationBackHandler` replaces the deprecated `PredictiveBackHandler`. **[docs]** [What's new in 1.10](https://kotlinlang.org/docs/multiplatform/whats-new-compose-110.html)
- The visible back button does exactly the same as the gesture, and says where it leads or "Back".

## Screens change shape

On displays from 600 dp, Android ignores a locked orientation for apps that target 16. **[docs]** Do not lock it to avoid layout work. People who use very large text may also turn the phone to get longer lines, so landscape must work.

## Same or native?

Share the layout, words and colours. Keep what belongs to the platform: the back gesture, scrolling, text selection, keyboards, and system dialogs for photos, permissions and sharing.
