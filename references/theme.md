# Theme

Example, in `examples/shared/src/commonMain/kotlin/example/library/theme/`: `Look.kt` makes a whole theme from a few decisions, `Looks.kt` has three of them, `LibraryTheme.kt` applies one.

## Colours

- Set every colour role that Material's components may use, in light and dark. A role that is left out keeps Material's default, which is where stray purple comes from. **[ran]** People often forget `secondaryContainer` (selected chips and tabs), `surfaceContainerLow` to `surfaceContainerHighest` (cards, menus, dialogs, bars), `inverseSurface` (snackbars) and `outlineVariant` (dividers). `Palette.toColorScheme()` in `Look.kt` fills every role from ten chosen colours.
- Use roles by meaning in screens (`primary`, `onSurfaceVariant`), never a hex value.
- Dark is its own palette, not the light one inverted. A strong colour on white is often too dark on black, so `primary` becomes a lighter tone. **[advice]**
- `onSurfaceVariant` is for less important text and still needs 4.5 contrast.
- Text on a coloured area that is not a role, such as a book cover, needs 4.5 too. Test it with the same function.
- Test the pairs, as in `ContrastTest.kt`. A palette in a test cannot get worse unnoticed.
- `ColorScheme` has no high-contrast version. For the iPhone setting Increase Contrast, supply extra colours and switch to them yourself. **[docs]** [iOS accessibility](https://kotlinlang.org/docs/multiplatform/compose-ios-accessibility.html). Not in the example.

## Text styles

- Four to six styles are enough. Neighbouring styles should differ clearly, for example 34, 22, 18 and 16 sp. One very large style (64 sp in the poster) is for a few short words.
- Body text: 18 sp for older people, 16 to 17 for a general audience **[advice]**. Apple's default is 17 points and its minimum 11 **[docs]** [HIG](https://developer.apple.com/design/human-interface-guidelines/accessibility).
- Do not start with giant text "for accessibility". Most people see the default size, and those who need more have set it on their phone.
- Titles may start large, but they grow less than body text at large settings, so check that they are still clearly the title. Weight helps when the sizes come close.
- Line height in `em` follows the font size, also when `WholeWords` makes it smaller. About 1.1 to 1.25 for titles and 1.4 to 1.5 for body **[advice]**. Never in `dp`. Then set `bodySmall` in `em` too, or text fields with a label crash **[ran]**; see `forms.md`.
- Avoid thin weights and text in capitals. Do not justify text.

## Spacing and size

- Keep a short list, for example 8, 16, 28 and 48 dp, and a screen edge of 20 dp.
- `dp`, not `sp`: if gaps grew with the text, the text would lose the width it needs.
- Controls: `heightIn(min = 56.dp)`. Never `height`.
- Limit the content width, about 560 dp, so that lines stay readable on tablets.
- Icons that carry meaning should grow with the text **[docs]** [HIG](https://developer.apple.com/design/human-interface-guidelines/typography). `with(LocalDensity.current) { 24.sp.toDp() }` does this.

## Material 3

Use its buttons, checkboxes and text fields: they bring roles, states and focus. Change them through the theme and their parameters. Build your own component only when Material has none that fits, and then add the semantics yourself.
