# compose-accessible-ui

A skill for [Claude](https://claude.com/claude-code) about one thing: Compose Multiplatform screens for Android and iPhone that look good **and** still work at the largest text size in the phone's accessibility settings.

![The same screen before and after, at normal and at the largest text size](images/before-after.png)

> **Early version, work in progress.** Large text is the part that is tested well. The advice about visual design is a judgement, shown on a few example screens. The part about screen readers comes from listening to TalkBack and VoiceOver on an emulator and a simulator, not on real phones. The part about motion is short. Not covered yet: dialogs, tablets and right-to-left languages.

## What it does

With this skill, Claude

- chooses a visual direction before writing code, offers real alternatives, then draws the page and looks at it, so that the app does not look like a Material sample
- sets up a Material 3 theme for light and dark, with normal text that grows with the phone's setting and is never capped
- builds layouts that change when text is large: columns go below each other, pages scroll, the main button stays reachable, words stay whole
- builds forms where the question, the error and the answer stay visible above the keyboard
- makes pages that make sense when they are only heard, and can print what TalkBack and VoiceOver say on them
- takes care of touch size, contrast and reduced motion
- knows where Android and iPhone differ. For example, Compose 1.13.0 enlarges text on iPhone at most 1.8 times, much less than iPhone's own apps
- writes UI tests that find text that is cut off, split or overlapping

One page in three directions, with the same words and the same tests:

![Three looks of one page, at normal and at the largest text size](images/looks.png)

![A form at normal text, and at the largest text with the keyboard open](images/form.png)

## Install

Copy this folder to `~/.claude/skills/compose-accessible-ui` for all your projects, or to `.claude/skills/compose-accessible-ui` inside one project. Start a new Claude Code session. Claude uses the skill by itself when you work on Compose screens, or when you type `/compose-accessible-ui`.

`examples/` and `images/` are for people and for checking. The skill refers to the Kotlin files in `examples/`, so keep that folder.

## Tested versions

| | |
|---|---|
| Compose Multiplatform, Material 3 | 1.13.0 |
| Kotlin | 2.5.0 |
| Gradle, Android Gradle Plugin | 9.8.1, 9.4.1 |
| JDK | 21 |
| Android | minSdk 24, compileSdk 37.1 |
| Robolectric (tests only) | 4.18.1 |
| Xcode | 27.3 |

**Compiled:** every Kotlin file in `examples/`, for Android, iPhone and the iPhone simulator. The short snippets inside the reference texts were not compiled on their own.

**Run:** the UI tests, on Android 8 and 17 through Robolectric and on an iOS 27 simulator, in English and Greek, at the default and the largest text, 320 x 568 dp, and in landscape at the largest text. The example app itself on one Android emulator and one iPhone simulator, the form also with the on-screen keyboard at the largest text, the three looks also in dark and in Greek. TalkBack and VoiceOver read the book page, the form, the reading list and the three looks there, in English.

**Not tested:** real phones, people who use a screen reader every day, screen readers in Greek, saved names and passwords in forms, right-to-left languages, tablets, iOS versions before 27, Android 7.

## Does it help?

Three small trials, not a proof. The first was done before the parts about forms and the longer part about design were added. Two fresh Claude agents built the same new screen for another app, one with the skill and one without.

- Both screens scrolled, kept all content and had their own look.
- With the skill, the code compiled and all its tests passed at the first try, on both platforms. Text on iPhone grew as far as in Apple's own apps.
- Without it, the code compiled, but three of its own tests failed on iPhone. These were false alarms from `hasVisualOverflow`, which the skill warns about. Its text stopped at 1.8 times on iPhone, and a long Greek surname was cut in two at the largest text. The screen made with the skill kept the same name whole.

A second trial, after the longer part about design was added, asked for a page of a bicycle repair shop. One person saw both pages without knowing which was which, and **preferred the one made without the skill**. It showed the customer's whole bicycle, with the worn tyre in red and the shop's question pointing at it. The page made with the skill was tidy, but its picture was only decoration, and it was built much like one of the examples here. Its text did grow further on iPhone. It also took more time (342 seconds instead of 234) and about half as many tokens again. The design guide was changed because of this.

A third trial tested the changed guide with a page of an open-air pool: two pages with the skill, two without. The same person saw all four in random order, again without knowing which was which. **First place went to a page made with the skill, second place to one made without it.** The other two were not ranked. All four compiled, their own Android tests passed, and no cut-off text was seen on one iPhone simulator (top of the page only) and one Android emulator. The pages with the skill needed more than twice as much code, about 60 % more tokens and about 70 % more time. So the change seems to have helped, but the skill does not win every time.

In a separate check, an agent that saw only skill descriptions chose this skill correctly for 18 of 18 requests (`evals/trigger-queries.json`). The description was changed a little and three requests were added afterwards; this was not checked again. The usual automatic trigger test was not run.

## Run the example

You need the Android SDK, and Xcode for iPhone. Run these in `examples/`:

```bash
./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

```bash
./gradlew :androidApp:installDebug
```

```bash
./run-ios.sh booted
```

Other pages are `bookbefore`, `card` (the form), `wishes` (a list for screen readers), `app` (all of them behind a bottom bar), `poster`, `slip` and `shelf`: `./run-ios.sh booted card`, or on Android:

```bash
adb shell am start -n example.library/.android.MainActivity --es page card
```

To draw the pages into `shared/build/pictures`, without a phone:

```bash
./gradlew :shared:testAndroidHostTest --tests '*Pictures'
```

To read what VoiceOver or TalkBack says on a page (the first lines of each script say what it needs):

```bash
./listen-ios.sh <simulator id> wishes
```

```bash
./listen-android.py wishes
```

## How it was made

This skill was built with Claude: Claude wrote the text and the code, and an Android developer set the goal. This is a first version: the rules have not had a full human review yet. Facts are marked with how they were checked: heard, run, official documentation, Compose source code, or advice. If you find a mistake, please open an issue.

## Licence

[MIT](LICENSE). The Gradle wrapper files in `examples/` (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) belong to Gradle and use the Apache License 2.0.
