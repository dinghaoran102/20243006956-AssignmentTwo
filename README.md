# COMPX202 Assignment Two — Whack-a-Mole

- **Student ID:** 20243006956
- **Author:** [dinghaoran102](https://github.com/dinghaoran102)
- **Submission repository:** <https://github.com/dinghaoran102/20243006956-AssignmentTwo>
- **Same history:** <https://github.com/dinghaoran102/Assignment-two>

A Java Android implementation of the classic Whack-a-Mole arcade game, written for
COMPX202/Y05853 Assignment Two. The app presents a 3x3 board of mole holes, runs a
30-second round in which a mole pops up in a random hole for one second at a time,
records the player's name, avatar and score, and keeps a top-five leaderboard.

The implementation follows the four XML layout wireframes (Appendix A), the activity
state diagram (Appendix C) and the UML class diagram (Appendix D) supplied with the
brief. The game loop and countdown use the `Handler` and `CountDownTimer` approach
recommended in Appendix E.

## Contents

- [Screenshots](#screenshots)
- [Features](#features)
- [How to play](#how-to-play)
- [Game rules and timing](#game-rules-and-timing)
- [Screens and navigation](#screens-and-navigation)
- [Class design](#class-design)
- [Design patterns](#design-patterns)
- [Project structure](#project-structure)
- [Build and run](#build-and-run)
- [Testing](#testing)
- [Documentation and supplied assets](#documentation-and-supplied-assets)

## Screenshots

The four images below are the **reference screens supplied with the brief**
(`docs/brief/`). They show the target look of each screen; they are not captures of
this build.

| MainActivity | GameActivity |
| --- | --- |
| ![Reference MainActivity](<docs/brief/Screenshot_main.png>) | ![Reference GameActivity](<docs/brief/Screenshot_game.png>) |
| **PlayerActivity** | **LeaderboardActivity** |
| ![Reference PlayerActivity](<docs/brief/Screenshot_player.png>) | ![Reference LeaderboardActivity](<docs/brief/Screenshot_leaderboard.png>) |

## Features

- **Four activities** — `MainActivity`, `GameActivity`, `PlayerActivity` and
  `LeaderboardActivity` — matching the state diagram.
- **3x3 mole board** with the supplied hole artwork. One mole is shown at a time in
  a random hole; the same hole is never chosen twice in a row.
- **30-second round.** A `CountDownTimer` updates the `Time: N` label once per second
  and ends the round at zero.
- **One-second mole loop.** A `Handler` posts a repeating `Runnable` that moves the
  mole every second, so the UI thread is never blocked.
- **One point per whack.** A tap only scores while the round is running and the
  tapped hole is actually showing its mole. Tapping an empty hole is ignored and
  misses cost nothing.
- **Score hand-off.** When the countdown finishes, `GameLogic` opens `PlayerActivity`
  with the final score in an explicit `Intent` extra (`EXTRA_FINAL_SCORE`), and
  `GameActivity` finishes itself.
- **Player form.** The player enters a name and picks one of six avatar colours
  (Grey, Blue, Orange, Green, Purple, Pink). A blank name is rejected with a toast.
- **Shared top-five leaderboard.** `Leaderboard` is a Singleton that keeps the five
  highest scores in descending order.
- **Leaderboard screen.** Each row shows the player's avatar, `<name> scored:` and
  the score; rows with no player are hidden.
- **Clean lifecycle.** Leaving a round early cancels both the mole loop and the
  countdown, so no stale callback can open the player screen after the game has
  been left.

## How to play

1. Launch the app to reach **MainActivity**.
2. Tap **Play Game** to start a 30-second round.
3. Tap the mole whenever it appears. Each hit adds one point.
4. When the countdown reaches zero, the score submission screen opens.
5. Enter a name, choose an avatar colour and tap **Submit**.
6. The **Leaderboard** shows the five best scores, highest first. Press Back to
   return to the main menu, or choose **Leaderboard** from the main menu at any
   time.

## Game rules and timing

| Rule | Behaviour |
| --- | --- |
| Round length | 30,000 ms (`GAME_DURATION`). The countdown ticks every 1,000 ms (`TIMER_INTERVAL`). |
| Timer label | `Time: N`, where `N` is the number of whole seconds remaining. The round begins at 30 and the last update shows 0. |
| Mole display time | 1,000 ms (`MOLE_DISPLAY_TIME`). The first mole appears immediately when the round starts; a new one appears each second after that. |
| Mole placement | Uniformly random over the nine holes. When there is more than one hole, the hole that just held the mole is excluded, so the mole always moves. |
| Whacking | One point is added only when the round is running **and** the tapped hole's mole is visible. The mole then hides immediately. |
| Misses | Tapping an empty hole or tapping after the round has ended does nothing; there is no penalty and no score deduction. |
| Round end | The mole is hidden, both clocks are stopped, and `PlayerActivity` is opened with the final score. `GameActivity` is finished so Back cannot return to a finished round. |
| Name | Leading and trailing spaces are trimmed. An empty name shows the toast `Please enter your name` and keeps the player on the form. |
| Avatar | Six choices: Grey, Blue, Orange, Green, Purple and Pink, each mapped to the matching supplied mole image. No colour is pre-selected; if the player does not choose one, Grey is used. The selected `Drawable` is stored with the player. |
| Leaderboard | After every submission the list is sorted by score, descending, and trimmed to the five highest scores. Unused rows on the screen are hidden. |
| Storage | The leaderboard is held in memory by the Singleton for the lifetime of the app process. It is not written to storage, so it resets when the app process is restarted. |

Ties on the leaderboard keep the order in which the players were submitted (the
sort is stable). A new score is added before the list is sorted and trimmed, so a
score that beats the current fifth place displaces it; a score equal to or lower
than the fifth place is dropped.

## Screens and navigation

![UML state diagram](<docs/diagrams/UML State Diagram.png>)

The supplied state diagram maps directly onto the four activities:

| From | Action | To | Implementation |
| --- | --- | --- | --- |
| — | Application launched | MainActivity | Launcher activity in `AndroidManifest.xml`. |
| MainActivity | **Play Game** | GameActivity | `MainActivity.onClickPlay(View)` starts `GameActivity`. |
| GameActivity | Back button | MainActivity | `GameActivity` has `android:noHistory="true"`; destroying it calls `GameLogic.stopGame()`. |
| GameActivity | Countdown finishes | PlayerActivity | `GameLogic` starts `PlayerActivity` with `EXTRA_FINAL_SCORE` and finishes `GameActivity`. |
| PlayerActivity | **Submit** (valid name) | LeaderboardActivity | `PlayerActivity.onclickSubmit(View)` adds the `Player`, starts `LeaderboardActivity` and finishes itself. |
| PlayerActivity | Back button | MainActivity | `PlayerActivity` has `android:noHistory="true"`; no entry is saved. |
| LeaderboardActivity | Back button | MainActivity | `LeaderboardActivity` has `android:noHistory="true"`. |
| MainActivity | **Leaderboard** | LeaderboardActivity | `MainActivity.onClickLeaderboard(View)` starts `LeaderboardActivity`. |
| MainActivity | Back button | (app exits) | Launcher activity; the system leaves the app. |

The three non-launcher activities are declared `android:noHistory="true"` in the
manifest, so the back stack stays flat: Back from any later screen returns to the
main menu rather than stepping back through the game or the form. In addition,
`GameActivity` finishes itself as it hands over to `PlayerActivity`, and
`PlayerActivity` finishes itself after a successful submit, so neither a finished
round nor a submitted form can be resumed. All four activities are locked to
portrait orientation.

If the player leaves the game early with Back, `GameActivity.onDestroy()` calls
`GameLogic.stopGame()`. That method clears the pending `Handler` callback, cancels
the `CountDownTimer`, hides the mole and marks the game as no longer running, so no
late callback can navigate to `PlayerActivity`.

## Class design

![UML class diagram](<docs/diagrams/UML Class Diagram.png>)

The class diagram's classes, fields and methods are implemented as drawn. The table
below summarises each class; `docs/design.md` gives the member-by-member mapping and
lists the additions made beyond the diagram.

| Class | Role |
| --- | --- |
| `MainActivity` | Launcher screen. `onCreate`, `onClickPlay(View)` and `onClickLeaderboard(View)` provide navigation to the game and the leaderboard. |
| `GameActivity` | Builds the 3x3 board, collects the nine hole `ImageView`s and the two labels, creates one `GameLogic` and starts the round. |
| `GameLogic` | Game rules and timing: the 30 s `CountDownTimer`, the repeating `Handler` mole loop, the score, the nine `Mole` objects and the transition to `PlayerActivity`. |
| `Mole` | One hole: its grid index, its `ImageView` and its visible flag. `setVisible` swaps `img_without_mole` for `img_with_mole` and back. |
| `Player` | One finished game: name, avatar `Drawable` and score, exposed through three getters. |
| `Leaderboard` | Singleton that holds at most five `Player`s, sorted by score in descending order. |
| `PlayerActivity` | Displays the final score, validates the name, reads the selected avatar, adds the player to the shared leaderboard and opens the leaderboard screen. |
| `LeaderboardActivity` | Fills the five fixed rows from `Leaderboard.getInstance().getLeaderboard()` and hides the rows that are not in use. |

Relationships from the diagram are visible in the code: `GameActivity` owns exactly
one `GameLogic`; `GameLogic` owns nine `Mole` objects (one per hole); each of
`PlayerActivity` and `LeaderboardActivity` uses the single `Leaderboard`; and the
`Leaderboard` holds between zero and five `Player`s.

## Design patterns

### Singleton — `Leaderboard`

`Leaderboard` is the design pattern required by the class diagram. It has a private
constructor, a single private static instance and a public static `getInstance()`
method. Both `PlayerActivity` (which adds a score) and `LeaderboardActivity` (which
reads the scores) reach the same list through `Leaderboard.getInstance()`, without
the list having to travel through `Intent` extras or be rebuilt per screen.

```java
private static Leaderboard leaderboardInstance;
private final ArrayList<Player> leaderboard;
private static final int MAX_LEADERBOARD_SIZE = 5;

private Leaderboard() { ... }

public static synchronized Leaderboard getInstance() {
    if (leaderboardInstance == null) {
        leaderboardInstance = new Leaderboard();
    }
    return leaderboardInstance;
}
```

Because the instance lives in memory, the leaderboard survives navigation between
activities but resets if the app process is killed. That matches the supplied
diagram, which models the leaderboard as a singleton rather than as persisted data.

### MVC-style separation

The app follows an MVC-style split between data, rules and screens:

- **Model** — `Mole` (the state of one hole), `Player` (one completed game) and
  `Leaderboard` (the ordered collection of players) hold data and very little
  behaviour. They contain no Android navigation code.
- **Controller** — `GameLogic` owns the game rules: the two clocks, random hole
  selection, the score, the visible mole and the decision to open `PlayerActivity`
  at the end of a round. `GameActivity` does little more than inflate the board and
  connect the views; `PlayerActivity` validates and submits the form; and
  `LeaderboardActivity` reads the model and fills the rows.
- **View** — the four XML layouts and the widgets they contain. The activity
  classes act as view controllers: they inflate a layout, find its widgets and
  respond to clicks, while the round logic stays in `GameLogic`.

This is an MVC *style* rather than a strict framework: `GameLogic` is given the
`TextView` and `ImageView` references and is allowed to update those labels and
holes (and to start the player screen) directly. Keeping the clock and scoring code
in one object, driven through `startGame()` and `stopGame()`, is what keeps
`GameActivity` small and matches the `GameActivity` → `GameLogic` association in the
class diagram.

### State — activity navigation

The state diagram is implemented by the activity lifecycle itself. Each activity is
a state, each `Intent` is a transition, and `android:noHistory="true"` plus the
explicit `finish()` calls define how the back stack behaves:

- **MainActivity** — the home state and the only launcher activity.
- **GameActivity** — the running-round state. Back exits the state through
  `stopGame()`; the countdown finishing moves to the next state and finishes this
  one.
- **PlayerActivity** — the score-submission state. Submit moves on to the
  leaderboard; Back abandons the submission and returns to the menu.
- **LeaderboardActivity** — the read-only results state. Back returns to the menu.

This makes the four activities a small state machine whose transitions are exactly
the arrows in Appendix C. The `noHistory` flag (Appendix E, item 3) is what keeps
Back from any later state pointing at `MainActivity`.

### Other patterns and techniques

- **Callback/listener wiring.** The nine hole `OnClickListener`s are installed by the
  `GameLogic` constructor as anonymous callbacks. Each callback closes over its own
  `Mole` and checks the game state before scoring:

  ```java
  mole.getImageView().setOnClickListener(view -> {
      if (isGameRunning && mole.isVisible()) {
          currentScore++;
          hideMole();
          updateScoreText();
      }
  });
  ```

  This is Android's standard listener mechanism (an Observer-style callback); it is
  wiring rather than a separate hand-written pattern.
- **A small facade.** `GameActivity` deals with one object, `GameLogic`, instead of
  the `Handler`, `CountDownTimer`, `Random` and nine `Mole`s behind it. The
  constructor and the `startGame()` / `stopGame()` pair are the only entry points
  the activity needs.
- **Deliberately not used.** The optional bonus — a `ListView` with a custom
  `ArrayAdapter` — is not implemented. The leaderboard uses the five fixed
  `LinearLayout` rows from the supplied layout diagram, and rows that have no
  player are hidden.

## Project structure

```
Assignment-two/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/compx202/assignmenttwo/
│       │   │   ├── MainActivity.java           home screen and navigation
│       │   │   ├── GameActivity.java           game board, delegates to GameLogic
│       │   │   ├── PlayerActivity.java         name, avatar and submit form
│       │   │   ├── LeaderboardActivity.java    top-five score table
│       │   │   ├── GameLogic.java              round timer, mole loop, scoring
│       │   │   ├── Mole.java                   one hole and its visible state
│       │   │   ├── Player.java                 one finished game
│       │   │   └── Leaderboard.java            Singleton high-score list
│       │   └── res/
│       │       ├── layout/                     activity_main/game/player/leaderboard.xml
│       │       ├── drawable/                   banner, title, hole states, six coloured moles
│       │       ├── mipmap-*/                   launcher icons
│       │       └── values/                     colors, strings, theme
│       └── test/java/compx202/assignmenttwo/   LeaderboardTest.java
├── docs/
│   ├── design.md                               detailed UML/layout mapping
│   ├── diagrams/                               supplied UML and XML layout diagrams
│   └── brief/                                  supplied reference screens (not app captures)
├── gradle/                                     wrapper and version catalogue
├── build.gradle.kts, settings.gradle.kts, gradle.properties
├── gradlew, gradlew.bat
├── .gitignore
└── README.md
```

`local.properties` (the machine-specific `sdk.dir` path) is not committed.

## Build and run

### Requirements

- **JDK 17 or newer** (the Gradle wrapper uses Gradle 9.6.0 and the Android Gradle
  Plugin 9.4.1).
- The **Android SDK** with the API 37 platform, as required by `compileSdk = 37`.
  Build-tools are installed by Android Studio or the SDK manager as usual.
- **Android Studio** (a current version that supports Android Gradle Plugin 9.4.1),
  or a terminal with `ANDROID_HOME` / `ANDROID_SDK_ROOT` set.
- A device or emulator running **Android 7.0 (API 24) or newer**, since
  `minSdk = 24`.

| Setting | Value |
| --- | --- |
| Package / application ID | `compx202.assignmenttwo` |
| `minSdk` | 24 |
| `targetSdk` | 34 |
| `compileSdk` | 37 |
| Java source/target compatibility | Java 11 |
| Gradle / Android Gradle Plugin | 9.6.0 / 9.4.1 |

### Android Studio

1. Open the `Assignment-two` folder as an Android Studio project. Android Studio
   creates `local.properties` with the SDK location on your machine.
2. Let Gradle sync.
3. Select the `app` run configuration and a device or emulator, then press **Run**.

### Command line

From the repository root:

```bash
# Linux/macOS
./gradlew assembleDebug
./gradlew installDebug

# Windows
gradlew.bat assembleDebug
gradlew.bat installDebug
```

The debug APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

It can also be installed manually with
`adb install -r app/build/outputs/apk/debug/app-debug.apk`.

If `local.properties` is missing, create it with a line such as
`sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk`, or point
`ANDROID_HOME` at the SDK instead.

## Testing

`LeaderboardTest` (JUnit 4, in `app/src/test/java/compx202/assignmenttwo/`) is a
local unit test of `Leaderboard` and `Player`; it runs on the JVM (no device or
emulator needed). It checks that:

- `getInstance()` always returns the same Singleton, and a cleared board is empty;
- `Player` stores its name, score and avatar (a `null` avatar is accepted);
- each result is added, scores are sorted descending, and only the top five are
  kept;
- a new high score enters at the top and the previous fifth falls off, while a new
  low score on a full board is discarded;
- players with the same name are kept as separate entries, and equal scores keep
  their insertion order;
- boards smaller than five, zero and negative scores, and a `null` player are
  handled correctly;
- `getLeaderboard()` returns the live shared list (the same object on repeated
  reads), which is what lets `LeaderboardActivity` see what `PlayerActivity`
  submitted.

Run the unit tests from the repository root:

```bash
./gradlew testDebugUnitTest        # Linux/macOS
gradlew.bat testDebugUnitTest      # Windows
```

Build and test verification on the submitted checkout: `assembleDebug` produced the
debug APK and `LeaderboardTest` passed 14/14 on the JVM. The screens were not run on
an emulator or device during verification, so no captures of this build are included;
the four images in [Screenshots](#screenshots) are the brief's reference screens.

If the project is checked out under a path containing non-ASCII characters on a
Windows machine with a Chinese locale, Gradle's test worker can fail to read its
classpath and report `ClassNotFoundException` for `LeaderboardTest`. In that case,
put the checkout under an ASCII path, or pass the encoding argument directly, for
example `gradlew.bat testDebugUnitTest "-Dorg.gradle.jvmargs=-Dfile.encoding=GBK"`.

## Documentation and supplied assets

- [`docs/design.md`](docs/design.md) — a member-by-member map from the UML class and
  XML layout diagrams to the implementation, including the deliberate additions
  beyond the diagram.
- [`docs/diagrams/`](docs/diagrams/) — the supplied UML class diagram, UML state
  diagram and four XML layout diagrams, unmodified.
- [`docs/brief/`](docs/brief/) — the four reference screens from the brief, shown
  above and not to be confused with captures of this app.

The Whack-a-Mole artwork (banner, title, hole and mole images), the diagrams and the
reference screens were supplied as course resources for COMPX202 Assignment Two. The
application code in `app/src/main/java` and the layouts in `app/src/main/res/layout`
were written for this submission.
