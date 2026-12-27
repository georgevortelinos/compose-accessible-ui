# Tests for large text

Write the tests once in `commonTest`. They run on the iPhone simulator, and on Android without an emulator through Robolectric. JetBrains describes the setup in [Testing Compose Multiplatform UI](https://kotlinlang.org/docs/multiplatform/compose-test.html). The example has it working.

```bash
./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

## Dependencies

| Source set | Libraries |
|---|---|
| `commonTest` | `kotlin("test")`, `org.jetbrains.compose.ui:ui-test` |
| `androidHostTest` | `androidx.compose.ui:ui-test-manifest`, `org.robolectric:robolectric` |

The Android part also needs `withHostTest { isIncludeAndroidResources = true }`. See `examples/shared/build.gradle.kts`.

## Copy these

| File | What it does |
|---|---|
| `commonTest/…/TextChecks.kt` | `assertTextIsReadable()` and `assertPressablesAreAtLeast()` |
| `commonTest/…/ScreenTest.kt` with its Android and iOS parts | `useLargestText()` and `useLandscape()` on each platform. Put your own theme here |
| `androidHostTest/…/Pictures.kt` | Draws the pages at both sizes, light and dark, into `shared/build/pictures` |
| `commonTest/…/SpokenChecks.kt` | `assertMakesSenseWhenSpoken()`: buttons without a name, with the same name or with a name that is said twice, signs without words, messages that are read too early, a page without a heading |
| `commonTest/…/TextChecksTest.kt`, `SpokenTest.kt` | Prove that each check finds its mistake |

A screen test is then short:

```kotlin
@Test
fun greekIsReadableAtTheLargestSize() {
    useLargestText()
    test({ BookPage(GreekBook) {} }) { assertTextIsReadable() }
}
```

`assertTextIsReadable` scrolls to every text and reports text that is cut off, ends in dots, has a word cut in two, lies outside the screen, is hidden by a parent, or overlaps another text. In a text field it reports typed text that is partly hidden.

The example passes its words into the page as a value, so a shared test can show both languages. An app with string resources needs another way, for example a page that takes its texts as a parameter, or `RuntimeEnvironment.setQualifiers("+el")` in tests that run only on Android. **[advice]**, not in the example.

## Which cases

For each screen: default text in one language, largest text in every language, and the main task done at the largest text (scroll to the button, press it, see the result), once upright and once in landscape. Use 320 x 568 dp. Add the state with an error and the state with the longest real data: names and addresses break layouts more often than labels.

## Traps **[ran]**, except where marked

- **`hasVisualOverflow` is true for good text.** For a plain `Text` it can be true when the text is only narrower than the room it was offered. Compare the lines with the size, as `TextChecks.kt` does.
- **`DeviceConfigurationOverride.FontScale` and `ForcedSize` throw on iOS** **[source]**. Set the scale with Robolectric on Android and with `LocalDensity` on iOS.
- **Robolectric needs `@GraphicsMode(NATIVE)` and Android 8 (26) or newer.** On 24, text is not measured with real fonts: a word that was cut in two was not found, and the test passed.
- **iOS tests have no view controller.** `LocalUIViewController` is missing, so give the theme its text styles directly, as `ScreenTest.ios.kt` does.
- **Tests have no clock and no home indicator.** Mistakes with insets are not found. A coloured strip in the wrong place passed every test and was seen on the phone.
- **`captureToImage` with Robolectric gave empty pictures** when other tests had run before in the same process. `Pictures.kt` draws the view into a bitmap instead, and fails if a picture is empty.
- **A check that never failed proves nothing.** Break the screen once and see the test fail.

## What tests cannot say

- Whether it looks good. Draw the pages with `Pictures.kt` and look at them, then once on both platforms. The questions to ask are in `design-direction.md`.
- Whether it makes sense when spoken. `listen-ios.sh` and `listen-android.py` print what VoiceOver and TalkBack say; see `screen-readers.md`. Then turn them on yourself, on a real phone, and do the main task without looking.
- Whether it is quick enough and the keyboard behaves. Use a real phone, not the newest one.

### Set the size by hand

Android (put it back with `1.0`):

```bash
adb shell settings put system font_scale 2.0
```

iPhone simulator (put it back with `large`):

```bash
xcrun simctl ui booted content_size accessibility-extra-extra-extra-large
```

More checks exist but are not in the example: Android's `enableAccessibilityChecks()` finds missing labels and low contrast **[docs]** [Android](https://developer.android.com/develop/ui/compose/accessibility/testing), and Xcode's `performAccessibilityAudit()` works on Compose screens **[docs]** [JetBrains](https://kotlinlang.org/docs/multiplatform/compose-ios-accessibility.html).
