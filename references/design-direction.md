# Choosing a direction

A generic screen is one where nobody decided anything: default colours, a card around every group, all text about the same size, two buttons of equal weight. Decide first. Each later choice then has an answer.

All of this is **[advice]**, unless marked. The pictures and the code are in `examples/`: one page, with the same words and the same tests, in three directions.

![Poster, slip and shelf, at normal and at the largest text](../images/looks.png)

## 1. Look before you draw

- Read the real content: the longest title, the emptiest list, the text that is always there.
- Name **the one thing people open this page for**. On the page of borrowed books it is "how long do I still have?", not "my books".
- If the app already has a look, keep it, and use this page only to make it clearer. A new look needs a yes from the person.

## 2. Write five lines

1. **Who and what.** Who opens this page, and what they came to do.
2. **One idea.** A concrete thing from the subject's own world, not an adjective. "Clean and modern" leads nowhere.
3. **What it shows.** The person's own thing in its present state, and what the picture tells before anyone reads. See "Show the thing" below.
4. **One thing to remember.** The rest supports it. It may be warm and detailed, as long as nothing competes for first place.
5. **What it will not do.** This stops the look from drifting back to the defaults.

| | Poster | Slip | Shelf |
|---|---|---|---|
| Idea | a library poster | the slip in the back of a book | a pile of books |
| To remember | one flat marigold field up to the edges | the next date, stamped in red | every loan is a book |
| First thing you see | how long is left | the date | the books |
| Titles | very heavy, very large | typewriter | serif |
| Corners | nearly square | square | round button, square books |
| Will not do | cards, shadows, a second accent | fields of colour, pictures | borders, icons |

To find ideas, ask what people handled before there was an app: a ticket, a label, a map, a tool, a page of a notebook. Take how it is **ordered** and what it makes large, not its paper texture. An idea is good when it answers questions about layout. The slip says "dates in front, one line each"; the pile says "the next one is on top".

**These three are examples, not a menu.** They are plain on purpose, so that three looks fit one page. Take the reusable parts from them (theme, layout, tests), not the composition. A block of colour with large words and a plain list below is Poster again, in any colour. If your page can be described like that, go back to the idea.

## 3. Offer a choice

When the look is open, offer two or three directions and let the person pick. They have to differ in **what comes first and how the page is built**. The same layout in three colours is one direction.

Describe each in two sentences, or draw it: a real Compose page and a picture test (step 7) take little longer than a mock-up, and they show the largest text too. If nobody can be asked, choose one, keep it in the theme so that it is easy to change, and say in the summary that it was your choice.

## 4. Decide in this order

**What is large.** Put the answer people came for in the largest text, not the name of the page. Neighbouring sizes should differ clearly. Use size and weight, not five greys.

**Colour.** Choose about seven: background, text, quieter text, line, action, the field to remember, error. `Palette.toColorScheme()` in `Look.kt` makes all of Material's roles from them.

- Take colours from the subject.
- The colour for pressing means "press me" and nothing else. Apple also asks not to give one colour two meanings. **[docs]** [HIG, Color](https://developer.apple.com/design/human-interface-guidelines/color)
- One large area of a strong colour looks decided. The same colour in ten small places looks restless.
- A light background may have a tint, if the idea asks for one. Cream paper with a serif and an orange-brown accent has itself become a default look.

**Type.** The system's fonts bring every language of the phone. `FontFamily.Serif` and `FontFamily.Monospace` give two more voices without adding a font; both had Greek with accents on an Android emulator and an iPhone simulator. **[ran]** Use them for titles and keep body text in the normal font. A brand font belongs in `composeResources/font` **[docs]** [resources](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-usage.html). Check its letters in every language of the app first: missing ones come from another font, and a title then looks broken.

**Order and space.** Start everything at one left edge. More room between groups than inside them replaces most cards and dividers. Do not make every gap the same.

**Shape.** One corner size for what can be pressed. Other things get their shape from the idea.

**Words.** "Keep them longer" is part of the design. "Submit" is not.

## 5. Show the thing

Most pages are about something that can be drawn: a plant, a house, a suitcase, a route. Showing it is often what separates the page of this one shop from a tidy page of any shop. With no photos, draw it on a `Canvas`.

- **Draw this one, not the category.** The text says "tall fern in a blue pot", so draw a tall fern in a blue pot. A leaf in the corner is decoration.
- **Draw it whole and finished.** Spend real effort here: right proportions, the parts people know it by, two or three details that make them smile. Build it from named parts (`pot`, `stem`, `leaf`), draw it into a picture, and correct what looks wrong. If it still looks clumsy, simplify the style, not the thing.
- **Let it carry information.** Mark what the text talks about in the picture itself: the dry leaf is brown, the next stop is filled. The words still say it too, because colour is never the only sign.
- **Connect it to the words.** Put the question or the state beside the part it is about, and let a shape, a line or a position join the two.
- **Let it answer.** When the person presses something that changes the thing, the picture changes as well.
- **Give it a place at the largest text.** It keeps its size while the words grow, and it must not push the answer people came for off the first screenful.

Some pages have nothing to draw: settings, a long form, a legal text. Then none is right. An empty grey box is not a picture, and an icon before every line is not decoration. If the drawing only repeats the words, describe it to nobody; if it says more, give it a `contentDescription`.

This part comes from two small blind comparisons by one person (see the README). In both, a page with the thing drawn whole came first. It is **[advice]**, not a finding.

## 6. Make it survive

- **Draw the largest size at the same time.** The idea has to live in things that can grow: a field of colour, a line, a frame, an order. Small labels, dense rows and text over a photo do not survive. The books simply become thicker.
- **The first screenful** at the largest size shows what the page is about, not only a picture.
- **Rows of a list change together.** If each row decides for itself, dates stand beside some titles and above others. Measure the widest one and give it to all rows (`BesideOrBelow.kt`). **[ran]**
- **Dark is a second drawing of the idea.** The marigold field became dark blue with marigold letters; darkened marigold was a muddy brown. Pictures and book covers keep their colours.
- **Colour at the top goes up behind the clock**, and stays there while the page scrolls (`field` in `ActionScreen.kt`). The clock is dark in the light theme and light in the dark theme, so the colour must fit it.
- **iPhone's font is wider.** A large line that fitted on Android broke in two on iPhone at the same size. **[ran]** Leave about a tenth of the width free.

## 7. Look at it

Tests cannot see an ugly page. `Pictures.kt` draws every page at normal and largest text, in light and dark, in a few seconds and without a phone:

```bash
./gradlew :shared:testAndroidHostTest --tests '*Pictures'
```

The pictures have Android's fonts and no clock or home indicator. **Look once on both platforms as well**: here, a coloured strip in the middle of the page showed up only there. **[ran]**

Open the pictures and ask:

1. **From far away**, or with half-closed eyes: is one thing clearly first? Is it what people came for?
2. **Without the words**: can you still tell what kind of app it is?
3. **Beside a Material sample**: what is different apart from the colour?
4. **Cover the picture**: what does the page no longer tell? If nothing is lost, the picture is only decoration. Give it a job.
5. **What says nothing?** Remove lines, boxes and icons that are there from habit. Keep what makes this the page of this shop, also when it is only charming.
6. **At the largest text**: is it still the same design, or only the same text?

Change one thing, draw again. Two or three rounds are normal.

## Signs of a default look

- Material's purple, or its lilac tint on cards because some colour roles were not set
- A card around every group, or cards inside cards
- Every row the same: icon, title, grey line, arrow
- A greeting or the app's name in the largest text
- Small grey text for things people need to read
- Gradients, blur or shadows that say nothing
- Emoji as icons
- A cropped shape in a corner that could belong to any app of the kind
- A careful page: nothing wrong with it, and nothing to tell a friend about
- A look copied from the last project

If the person wants a plain Material app, that is a decision too. Then do steps 1, 4, 6 and 7, and leave the idea out.

## Repairing a page that is "too plain"

Do these in order, and stop when it is good. The first two change the most.

1. Make the one important thing much larger.
2. Show the thing the page is about, and connect it to the words.
3. Give one large area a colour.
4. Remove boxes, icons and lines that are there from habit. Group with space.
5. Set the type for titles.
