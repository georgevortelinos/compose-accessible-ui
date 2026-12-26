# How text grows

## Android

- The setting goes up to 200 % since Android 14. The scaling is not linear: small text grows more than large text. **[docs]** [Android 14](https://developer.android.com/about/versions/14/features)
- Compose uses its own copy of these curves on every Android version, not only from 14. **[source]** `AndroidDensity.android.kt`
- At 200 %, in Compose 1.13.0 **[ran]** `AndroidTextScaleTest.kt`:

| Style | On screen | Growth |
|---|---|---|
| 12 sp | 24 dp | 2.0 |
| 18 sp | 30 dp | 1.7 |
| 24 sp | 36 dp | 1.5 |
| 30 sp | 38 dp | 1.3 |

- So `size * fontScale` is wrong. Use `with(LocalDensity.current) { style.fontSize.toDp() }`. Android's documentation also says that `fontScale` is for information only.
- People can also enlarge everything with the *display size* setting, which makes the screen narrower in dp. Large text and a 320 dp width can happen together.

## iPhone

- iOS has twelve sizes. The last five, the accessibility sizes, appear after switching on Larger Accessibility Sizes. At the largest, Apple's body style goes from 17 to 53 points. **[docs]** [HIG, typography](https://developer.apple.com/design/human-interface-guidelines/typography)
- Compose turns the setting into one linear factor, at most 1.8 **[source]** `FontScale.ios.kt`:

| iOS setting | Compose factor |
|---|---|
| Large (default) | 1.0 |
| XL, XXL, XXXL | 1.1, 1.2, 1.3 |
| AX1, AX2, AX3, AX4, AX5 | 1.4, 1.5, 1.6, 1.7, 1.8 |

- The result: 18 sp is 32 points at the largest setting. Apple's tool for custom sizes, `UIFontMetrics`, gives 51. **[ran]** `IosTextScaleTest.kt`
- Apple recommends at least 200 %. **[docs]** [HIG, accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)

### Closing the gap

`SystemSized.ios.kt` asks `UIFontMetrics` for the size of each text style and divides by Compose's factor. The text styles in the theme are then as large as in other apps, and update while the app is open. **[ran]** on an iPhone simulator.

- It changes the theme's styles, not `LocalDensity`, for two reasons: titles should grow less than body text, and on iOS popups ignore a changed `LocalDensity` **[source]** `FontScaleTest.kt`.
- Only text that uses these styles grows. `fontSize = 14.sp` in a screen does not. Neither do Material styles that the function does not list, so list every style in use.
- It is a choice. It makes layouts work harder: at 51 points a phone shows about ten letters in a line. For older people it is worth it. In an existing app, add it together with a check of every screen, and tell the person that all text will become larger for people with these settings.
- A later Compose version may change its factors. The division keeps the result correct, but run `IosTextScaleTest.kt` after an update.

## Never

- Cap the scale with a changed `LocalDensity` or `coerceAtMost` on `fontScale`. If one screen breaks, fix that screen.
- Give text a size in `dp` so that it does not grow.
- Shrink text to fit a box or to save a line.
- Add a text size setting inside the app instead of following the phone's.
