# Layouts that change with the text

Examples: `examples/shared/src/commonMain/kotlin/example/library/layout/`. **[ran]** on both platforms at the largest text, 320 dp wide, in English and Greek.

## Ask "does it fit?", not "is the text large?"

A limit such as `fontScale > 1.3f` is wrong for German at normal size, for a narrow phone and for split screen. Measure instead:

- **Equal parts** (two facts, two buttons): `SideBySide`. Columns while every child fits on one line, otherwise one below the other.
- **Chips and other short items:** `FlowRow`.
- **Icon or checkbox with text:** keep the row and give the text `weight(1f)`, so that it wraps, and `WholeWords`, because the room beside the icon is narrower than the page. With `weight` alone, a Greek word was cut in two on iPhone. **[ran]** If the icon takes a quarter of the width, put it above.
- **Label and value:** the label above the value works at every size.
- **Grids:** `GridCells.Adaptive`, with a minimum width that comes from the text: `(style.fontSize * 9).toDp()`.

**`BoxWithConstraints` cannot be used everywhere.** It crashes inside a parent that asks its children how large they want to be: `height(IntrinsicSize.Min)`, `width(IntrinsicSize.Max)`, often used for a picture beside a text. The message is "Asking for intrinsic measurements of SubcomposeLayout layouts is not supported". Lazy lists have the same limit. **[ran]** `SideBySide`, `BesideOrBelow` and `WholeWords` work there. For your own layout, use `Layout` and handle a width without a limit (`hasBoundedWidth`).

`Row` gives room to its children in order, so a long first text can leave nothing for the last one. That is why prices and buttons at the end of a row disappear first.

## The main button

`ActionScreen` pins the button to the bottom while the page is at least 20 times as high as the button's text. Otherwise the button comes after the content. A pinned button at the largest iPhone text, with the keyboard open, would leave almost nothing of the page.

- The limit of 20 is **[advice]**. Look at your own screen and change it.
- When the button is not pinned, less important actions come after it (`afterAction`), so that nobody scrolls past them to do the main task. Keep the page short.
- Put the message about the result next to the button.
- Snackbars and dialogs have the same problem. Dialogs need content that scrolls, or should be a full page.

## The bottom bar

`BottomBar.kt` works for four places, also in Greek at the largest text on 320 dp. **[ran]**

- **One size for all names**, made for the longest one. If each name shrinks for itself, the bar looks broken.
- **Little space at the sides** (4 dp) and `softWrap = false`, because a name that wraps is cut in two.
- **Names may shrink a little, then the bar gets two rows.** Shrinking alone also keeps one row, but it gives the smallest letters to the people who asked for the largest. **[advice]**
- The chosen place has a line as well as a colour, and `selectable(role = Role.Tab)`.
- Five places are too many at the largest text. Use fewer, or a page with the rest.

### A main button and a bar together

- **A page with one task has no bar**, for example one book, or a form with several steps. It has a way back instead. This is the best answer, because the button then has the bottom for itself. **[advice]**
- If both are needed, put the page above the bar with `PageAboveBar`. `ActionScreen` then measures the room that is left, and stops pinning its button earlier.
- The bar leaves room for the home indicator, and the page must not do it again: `consumeWindowInsets`.
- Hide the bar while someone types. The field needs the room, and the page would otherwise leave space for both the keyboard and the bar.

## Long words

At the largest text a single word can be wider than the screen. Compose then breaks it anywhere, as "Bibliothe" and "k", without a hyphen.

- `WholeWords` is a `TextAutoSize` that keeps the wanted size and goes lower only when the longest word does not fit. Use it for all text whose words must stay whole.
- Give its text style a `lineHeight` in `em`. In `sp` it stays the same when the letters shrink: a title that went to a smaller size was almost twice as high as needed. **[ran]**
- It stops at 14 sp, and a word that is still too long is then cut. That takes a word of about 20 letters on a narrow iPhone. Use a shorter word if it is yours. For names there is no better answer than the cut. **[advice]**
- `TextAutoSize.StepBased` is not made for this. It fills the box, so it also shrinks text that could simply wrap.
- `Hyphens.Auto` with `LineBreak.Paragraph` can help with long paragraphs on Android. The iOS text code of 1.13.0 does not use `Hyphens`. **[source]** So do not count on it in shared code.
- A text with `autoSize` may be measured several times. In long lists, use it only for titles.

## Numbers and units

Put a no-break space (`\u00A0`) between a number and its unit, as in "24 m²" or "85 €". Large text wraps often, and a lone "€" on the next line is confusing.

## Coloured areas up to the edge

`ActionScreen` keeps everything inside the screen edge. For a coloured header that reaches the edges, give the colour the full width and the text inside it the insets and the screen edge. Then check that the status bar's icons can be read on that colour, in light and dark. **[advice]**, not in the example.

## Languages

- Greek, German, Finnish and others are often much longer than English. Test the longest language you ship, not only English.
- Do not build sentences from pieces, and do not fix a text by shortening one translation.
- Capitals drop accents or look wrong in some languages. Do not transform text with `uppercase()`.
- Use `start` and `end`, never `left` and `right`, so that right-to-left languages work. The example was not tested right to left.

## Pictures

Pictures keep their size in `dp` or become smaller. They must not push the title off the first screenful at the largest text. Do not put text on top of photos: it grows over them, and its contrast cannot be guaranteed.
