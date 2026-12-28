---
name: compose-accessible-ui
description: Design, build, review and test Compose Multiplatform screens (Android and iPhone, Material 3) that look good and still work at the largest text size in the phone's accessibility settings. Use this whenever someone creates, redesigns, restyles or reviews a screen, theme or component in shared Compose UI code, and whenever they mention large text, font scale, Dynamic Type, text or buttons that are cut off, overlap or disappear, long translations, forms, text fields or a keyboard that covers them, older users, TalkBack, VoiceOver, contrast, touch targets or reduced motion in a Compose or KMP app (Android-only Jetpack Compose too), even if they only say "make this screen look better" or "it looks generic" and never say "accessibility". Not for SwiftUI-only, XML View, web or desktop UI, or for Compose work without UI, such as navigation graphs, state, recomposition performance, networking or build files.
---

# Compose UI that works at the largest text

Two problems usually come together: the screen looks like every other Material app, and it falls apart when someone turns the text size up. Solve them together. A screen with one clear idea is easier to enlarge than a crowded one. Large text is no reason for a careful, empty page: a rich picture and large text fit on the same screen when the page scrolls.

The rule behind everything here: **text starts at a normal size, grows as far as the phone's setting goes, and the layout gives way, not the text.** People who choose the largest size cannot read the screen otherwise, so capping it, or showing "…", takes the app away from them.

## Work in this order

1. **Look first.** Read the project's theme, its components and one finished screen. Keep its decisions and names. Do not bring in a second theme.
2. **Choose a direction** if the project has none, before writing code. See `references/design-direction.md`. Offer two or three that differ in what comes first and how the page is built, not only in colour. A look that exists already is kept.
3. **Set the theme**: colours, five or so text styles, spacing. See `references/theme.md`.
4. **Build the screen** so that it can change shape. See `references/layout.md`.
5. **Test it at the largest text on both platforms**, on a narrow phone, in the longest language. See `references/testing.md`.
6. **Draw it, look at it, change it.** Tests find cut-off text, not ugly screens. `Pictures.kt` makes pictures in seconds; ask the six questions in `references/design-direction.md`, then look once on both platforms.

For a small fix, go straight to the step it belongs to. For a review, use the checklist below and report what a person would notice ("the price disappears at the largest text"), with the file and line.

## What goes wrong without care

- **On iPhone, Compose stops too early.** Its largest scale is 1.8, so 18 sp becomes 32 points; Apple's own scaling makes it 51. Using `sp` is not enough. Either close the gap (`SystemSized.ios.kt`) or tell the person that it is there. See `references/text-size.md`.
- **Do not calculate with `fontScale`.** On Android at 200 %, 18 sp becomes 30 dp, not 36, and 30 sp becomes 38. Convert with `LocalDensity` (`sp.toDp()`), or measure the text.
- **Do not switch layouts at a font scale limit** such as `if (fontScale > 1.3f)`. The language and screen width matter as much. Ask whether the content fits (`SideBySide.kt`). `BoxWithConstraints` can answer too, but crashes inside `IntrinsicSize` parents.
- **Fixed heights cut text off.** Use `heightIn(min = …)`, and let the screen scroll.
- **`hasVisualOverflow` in tests gives false alarms.** Use the checks in `TextChecks.kt`.
- **`DeviceConfigurationOverride.FontScale` throws on iOS**, so it cannot be used in shared tests.
- **On iPhone, the page can move twice when the keyboard opens**, number keyboards have no "Next", and a hidden password reaches VoiceOver as plain text. See `references/forms.md` for any screen with a text field.
- **Animations already follow "reduce motion"** on both platforms. Do not write a second switch for normal Compose animations.

## Rules for a screen

- The largest text is what people came for, not the name of the page.
- One idea, one thing to remember. The rest supports it, and may be warm and detailed.
- When the page is about a thing, show that very thing in its present state, whole, and let the picture tell something. A cropped shape in a corner is only decoration.
- One main action, in one filled button. Others are quieter.
- The main button is pinned while there is room. When text is so large that it would cover the page, it follows the content (`ActionScreen.kt`).
- Everything scrolls, also screens that fit today.
- Things side by side go below each other when they no longer fit. Nothing is removed at large text.
- No `maxLines` or ellipsis on text people need. If a list must shorten a preview, the full text is one press away.
- One word is never cut in two. Shrinking a little is allowed only for this (`WholeWords.kt`).
- Text and buttons use `sp`; padding, gaps and pictures use `dp`, so large text does not waste its room on larger gaps.
- In a form, the label, help and error are above the field. The keyboard covers what is below it (`FormField.kt`).
- Result messages appear next to the button that caused them, and only then. At large text, the top of the page is out of sight; and a screen reader reads a live message that is there from the start before the title.
- An item that was just pressed does not disappear: VoiceOver would start again at the top. It stays, with a message and a way back.
- A button that is repeated in a list also says what it is about: "Remove, Bread for Beginners".
- A bottom bar has at most four places, all names in one size. When they do not fit, it gets two rows (`BottomBar.kt`). A page with one task has no bar.
- A visible way back with a word on it. iPhone has no system back button.
- Colour is never the only sign of a state.

## Checklist before saying it is done

- [ ] Default and largest text, on Android and iPhone, 320 dp wide, in the longest language
- [ ] Landscape or keyboard open: the field with its label and error is visible, and the main button can be reached
- [ ] Contrast: 4.5 for text, 3 for borders and icons that carry meaning, in light and dark
- [ ] Pressable things are at least 48 dp high and wide as people see them; 56 dp for older people
- [ ] Pictures looked at, light and dark: one thing is clearly first, the picture tells something, and it is the page of this app and no other
- [ ] Headings marked, decoration silent, rows read as one item, state is spoken, nothing is said twice
- [ ] Listened to once with TalkBack and VoiceOver (`listen-android.py`, `listen-ios.sh`), also after pressing the main button
- [ ] For a whole app or more than a few screens: one test that walks through all of it (`WalkTest.kt`), also after presses and with errors
- [ ] What was run and what was not is told to the person. Tests do not replace TalkBack and VoiceOver on a real phone

## Files

| Read | When |
|---|---|
| `references/design-direction.md` | A new look, a choice of looks, or "it looks too plain" |
| `references/theme.md` | Colours, text styles, spacing, dark theme |
| `references/text-size.md` | Anything about how text grows, or an iPhone that differs from Android |
| `references/layout.md` | Rows, pinned buttons, bottom bars, long words, long languages |
| `references/forms.md` | Any text field, errors, keyboard, passwords, suggestions |
| `references/screen-readers.md` | TalkBack, VoiceOver, lists with buttons, messages, touch size, contrast, motion |
| `references/android-ios.md` | Insets, keyboard, back, other platform differences |
| `references/testing.md` | UI tests for large text, long lists, a walk through the whole app |

`examples/` is a small project that compiles. The code is in `examples/shared/src/`: `BookPageBefore.kt` and `BookPage.kt` are the same screen before and after, `CardPage.kt` is a form, `WishPage.kt` a list made for screen readers, `home/` puts the pages behind a bottom bar, `looks/` has one page in three directions, `form/`, `layout/` and `theme/` hold the reusable parts, and `commonTest/` holds the checks. Adapt these parts to the project's own names. Do not copy the library look or the way its pages are built.

Facts in the references are marked: **[heard]** said by TalkBack or VoiceOver on an emulator or simulator, **[ran]** seen in this project's tests or on a simulator, **[docs]** in official documentation, **[source]** read in the Compose 1.13.0 source, **[advice]** a judgement. They were checked with Compose Multiplatform 1.13.0. With another version, check again those marked [ran] or [source].
