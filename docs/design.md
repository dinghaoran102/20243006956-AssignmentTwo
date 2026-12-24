# Design and implementation notes

This document is the detailed companion to the [README](../README.md). It maps the
supplied UML class diagram and the four XML layout wireframes onto the source files,
and records the small additions made beyond the diagrams so that the game behaves
correctly on Android. Full-size diagrams are in [`docs/diagrams/`](diagrams/).

## Source map

| Area | Files |
| --- | --- |
| Activities | `app/src/main/java/compx202/assignmenttwo/MainActivity.java`, `GameActivity.java`, `PlayerActivity.java`, `LeaderboardActivity.java` |
| Model classes | `app/src/main/java/compx202/assignmenttwo/Mole.java`, `Player.java`, `Leaderboard.java` |
| Game rules and timing | `app/src/main/java/compx202/assignmenttwo/GameLogic.java` |
| Layouts | `app/src/main/res/layout/activity_main.xml`, `activity_game.xml`, `activity_player.xml`, `activity_leaderboard.xml` |
| Manifest | `app/src/main/AndroidManifest.xml` |
| Strings, colours, theme | `app/src/main/res/values/strings.xml`, `colors.xml`, `themes.xml` |
| Artwork | `app/src/main/res/drawable/` (banner, title, two hole states, six coloured moles) and `mipmap-*/` (launcher icons) |
| Unit tests | `app/src/test/java/compx202/assignmenttwo/LeaderboardTest.java` |
| Build | `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml` |

## Class diagram mapping

### `GameActivity`

| Diagram member | Implementation |
| --- | --- |
| `- gameLogic : GameLogic` | `private GameLogic gameLogic;`, assigned in `onCreate` and never shared with another activity. |
| `+ onCreate(savedInstanceState: Bundle)` | Sets `activity_game.xml`, collects `R.id.iv_without_mole_01` … `R.id.iv_without_mole_09` into an `ArrayList<ImageView>` in grid order, finds `R.id.tv_score_text` and `R.id.tv_timer_text`, constructs `new GameLogic(this, moleViews, scoreText, timerText)` and calls `gameLogic.startGame()`. |
| *(not in diagram)* | `protected void onDestroy()` calls `gameLogic.stopGame()` before `super.onDestroy()`; see *Additions beyond the class diagram*. |

### `GameLogic`

| Diagram member | Implementation |
| --- | --- |
| `- MOLE_DISPLAY_TIME : long` | `private static final long MOLE_DISPLAY_TIME = 1000L;` — the interval between mole moves and the delay between loop posts. |
| `- GAME_DURATION : long` | `private static final long GAME_DURATION = 30000L;` — the round length passed to the `CountDownTimer`. |
| *(not in diagram)* | `private static final long TIMER_INTERVAL = 1000L;` — countdown tick interval. |
| *(not in diagram)* | `private static final int NO_MOLE = -1;` — sentinel for "no hole currently holds the mole". |
| `- currentScore : int` | Score for the current round; reset to 0 by `startGame()`. |
| `- timeRemaining : int` | Whole seconds still available; initialised to `GAME_DURATION / 1000L` and updated from each tick. |
| `- currentMoleIndex : int` | Index of the hole showing the mole, or `NO_MOLE`. |
| `- moleHandler : Handler` | `private final Handler moleHandler = new Handler(Looper.getMainLooper())` in the constructor, so the loop runs on the UI thread. |
| `- moleRunnable : Runnable` | `private final Runnable moleRunnable`, an anonymous `Runnable` that moves the mole and re-posts itself with `moleHandler.postDelayed(this, MOLE_DISPLAY_TIME)`. |
| `- gameTimer : CountDownTimer` | Created in `startTimer()`; the previous timer is cancelled first, and the field is set to `null` when the timer finishes. |
| `- random : Random` | `private final Random random = new Random()` in the constructor; used only for hole selection. |
| `- moles : ArrayList<Mole>` | Built in the constructor from the `ImageView` list: one `Mole` per hole, in grid order. |
| `- scoreTextView : TextView` | Reference supplied by `GameActivity`; written by `updateScoreText()`. |
| `- timerTextView : TextView` | Reference supplied by `GameActivity`; written by `updateTimerText()`. |
| `- isGameRunning : boolean` | `true` between `startGame()` and the end of the round or `stopGame()`. Guards scoring, ticks and the end-of-round navigation. |
| `- context : Context` | Activity context passed in the constructor; used for string resources and, at the end of the round, to start `PlayerActivity`. |

| Diagram method | Implementation |
| --- | --- |
| `+ GameLogic(context: Context, moleViews: ArrayList<ImageView>, scoreText: TextView, timerText: TextView)` | Stores the arguments, creates the `Random`, the `ArrayList<Mole>` and the main-looper `Handler`, wraps each `ImageView` in a `Mole`, and installs a click listener on every hole. |
| `+ startGame()` | Ignores a second call while a round is running. Resets the score, mole index and timer to their starting values, marks the game running, hides every mole, writes the initial labels and calls `startTimer()` and `startMoleLoop()`. |
| `+ startTimer()` | Cancels any existing timer and starts `new CountDownTimer(GAME_DURATION, TIMER_INTERVAL)`. `onTick` updates `timeRemaining` and the timer label while the game is running; `onFinish` stops the loop, hides the mole, clears the timer and calls `openPlayerScreen()`. |
| `- startMoleLoop()` | Removes any pending callback and posts `moleRunnable` once; the runnable re-posts itself, which makes the loop repeat every `MOLE_DISPLAY_TIME`. |
| `- stopMoleLoop()` | `moleHandler.removeCallbacks(moleRunnable)`, so no further mole moves run. |
| `- showMole(index: int)` | Bounds-checks the index, hides the previous mole, records `currentMoleIndex` and calls `setVisible(true)` on that hole's `Mole`. |
| `- hideMole()` | Calls `setVisible(false)` on the current hole, if any, and resets `currentMoleIndex` to `NO_MOLE`. |
| `- updateScoreText()` | Writes `getString(R.string.score_label, currentScore)` (`Score: N`) into the score label. |
| *(not in diagram)* | `private void updateTimerText()` — writes `getString(R.string.timer_label, timeRemaining)` (`Time: N`). |
| *(not in diagram)* | `public void stopGame()` — the early-exit cleanup used by `GameActivity.onDestroy()`. |
| *(not in diagram)* | `private void openPlayerScreen()` — creates the `Intent` for `PlayerActivity`, attaches `EXTRA_FINAL_SCORE`, starts it and finishes the activity if the context is a live `Activity`. |

Two behaviours inside the constructor's `moleRunnable` and click listeners are worth
noting because they are not visible in the class diagram:

- **Hole selection.** The runnable hides the current mole, draws a new index with
  `random.nextInt(moles.size())`, and if there is more than one hole redraws while
  the new index equals the previous one. This prevents the mole from appearing to
  stay still for a second.
- **Scoring.** The click listener on each hole is created in the constructor and
  closes over its own `Mole`. It increments `currentScore`, hides the mole and
  refreshes the score label only when `isGameRunning` is true and `mole.isVisible()`
  is true. Taps on empty holes, and taps after the round ends, do nothing.

The round ends in `onFinish()`. The guard `if (!isGameRunning) return;` means a
cancelled timer can never navigate; a genuinely running round sets
`timeRemaining = 0`, updates the timer label, sets `isGameRunning = false`, stops the
mole loop, hides the mole, clears `gameTimer` and calls `openPlayerScreen()`. That
method passes the score in `PlayerActivity.EXTRA_FINAL_SCORE` and calls
`activity.finish()` after `startActivity(intent)`, so the finished game is removed
from the back stack.

### `Mole`

| Diagram member | Implementation |
| --- | --- |
| `- index : int` | `private final int index;` — position 0 (top-left) to 8 (bottom-right). |
| `- imageView : ImageView` | `private final ImageView imageView;` — the hole view that draws this mole. |
| `- isVisible : boolean` | `private boolean isVisible;` — true while the mole is up and can be scored. |
| `+ Mole(index: int, imageView: ImageView)` | Stores both arguments, sets `isVisible = false` and calls `imageView.setImageResource(R.drawable.img_without_mole)` so the hole starts empty. |
| `+ getIndex() : int` | Returns `index`. |
| `+ getImageView() : ImageView` | Returns `imageView`. |
| `+ isVisible() : boolean` | Returns `isVisible`. |
| `+ setVisible(visible: boolean)` | Stores the flag and swaps the image between `R.drawable.img_with_mole` (visible) and `R.drawable.img_without_mole` (hidden). |

The image swap lives in `Mole`, so `GameLogic` (and the click listeners) only ever
change a boolean. No other Java class references `img_with_mole` or
`img_without_mole`; `activity_game.xml` uses `img_without_mole` only as the initial
`android:src` placeholder, which the `Mole` constructor immediately re-applies.

### `MainActivity`

| Diagram member | Implementation |
| --- | --- |
| `+ onCreate(savedInstanceState: Bundle)` | Calls `setContentView(R.layout.activity_main)`. The two buttons are wired declaratively with `android:onClick`; the activity holds no view fields. |
| `+ onClickPlay()` | `public void onClickPlay(View view)` — `startActivity(new Intent(this, GameActivity.class))`. |
| `+ onClickLeaderboard()` | `public void onClickLeaderboard(View view)` — `startActivity(new Intent(this, LeaderboardActivity.class))`. |

The diagram shows the two handlers without parameters; the `android:onClick`
mechanism calls them with the clicked `View`, which is why each takes a single
`View` parameter and is `public`. The class keeps no state of its own, so returning
to it always shows the fresh menu.

### `PlayerActivity`

| Diagram member | Implementation |
| --- | --- |
| `- tv_playerscore : TextView` | Bound to `R.id.tv_playerscore`; shows `Score: N`. |
| `- et_playername : EditText` | Bound to `R.id.et_playername`; the name entry field. |
| `- rg_avatar : RadioGroup` | Bound to `R.id.rg_avatar`; holds the six colour radio buttons. |
| `- finalScore : int` | `getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0)` — 0 if the screen is ever opened without the extra. |
| `- leaderboardInstance : Leaderboard` | `Leaderboard.getInstance()` — the same singleton `LeaderboardActivity` reads. |
| `+ onCreate(savedInstanceState: Bundle)` | Sets `activity_player.xml`, finds the three views, obtains the singleton, reads the score extra and writes the score label. |
| `+ onclickSubmit(view: View)` | Trims the name; rejects an empty name with the toast `Please enter your name`, moves focus to the field and returns; otherwise builds `new Player(name, getSelectedAvatar(), finalScore)`, adds it through `leaderboardInstance.updateLeaderboard(player)`, starts `LeaderboardActivity` and calls `finish()`. |
| *(not in diagram)* | `public static final String EXTRA_FINAL_SCORE = "compx202.assignmenttwo.EXTRA_FINAL_SCORE";` — the Intent contract with `GameLogic.openPlayerScreen()`. |
| *(not in diagram)* | `private Drawable getSelectedAvatar()` — maps the checked radio button to one of the six supplied mole images. |

The radio button IDs are new; the supplied layout diagram names only the
`RadioGroup`. The mapping in `getSelectedAvatar()` is:

| Checked radio button | Avatar drawable |
| --- | --- |
| `rb_grey` | `img_grey_mole` |
| `rb_blue` | `img_blue_mole` |
| `rb_orange` | `img_orange_mole` |
| `rb_green` | `img_green_mole` |
| `rb_purple` | `img_purple_mole` |
| `rb_pink` | `img_pink_mole` |

No radio button is pre-checked in the XML. If the player taps Submit without
choosing a colour, the `else` branch of `getSelectedAvatar()` uses `img_grey_mole`,
so Grey is the default avatar. This follows the brief, which allows either a
default avatar or a required selection; the reference screen also shows no
selection. The name is trimmed before it is stored, so a name of only spaces is
rejected like an empty one. The `EditText` is single-line
(`android:maxLines="1"`, `android:inputType="textPersonName"`); there is no
additional length limit.

### `LeaderboardActivity`

| Diagram member | Implementation |
| --- | --- |
| `+ onCreate(savedInstanceState: Bundle)` | Sets `activity_leaderboard.xml`, declares four ID arrays (rows 1–5, avatars 1–5, names 1–5, scores 1–5), reads `Leaderboard.getInstance().getLeaderboard()` and fills the rows in rank order. Rows with a player show the avatar `Drawable`, `getString(R.string.leaderboard_entry, name)` (`<name> scored:`) and the score as a string. Rows without a player are set to `View.GONE`. |
| *(not in diagram)* | Row IDs `row_leaderboard_1` … `row_leaderboard_5` were added to the layout so that a whole row can be hidden. |
| *(not in diagram)* | Banner and title IDs (`iv_leaderboard_banner`, `tv_leaderboard_title`) were added for completeness; the activity itself only uses the row, avatar, name and score IDs. |

The activity holds no fields and does no sorting: `Leaderboard` already keeps the
list in descending score order, so `LeaderboardActivity` simply renders positions
0–4 in row order.

### `Player`

| Diagram member | Implementation |
| --- | --- |
| `- playerName : String` | `private final String playerName;` — the trimmed name. |
| `- playerAvatar : Drawable` | `private final Drawable playerAvatar;` — the drawable chosen in `PlayerActivity`. |
| `- playerScore : int` | `private final int playerScore;` — the final score handed over by the game. |
| `+ Player(name, avatar, score)` | `public Player(String name, Drawable avatar, int score)` stores the three arguments. |
| `+ getPlayerName() : String` | Returns `playerName`. |
| `+ getPlayerAvatar() : Drawable` | Returns `playerAvatar`. |
| `+ getPlayerScore() : int` | Returns `playerScore`. |

`Player` is immutable: the fields are `final` and there are no setters. A leaderboard
entry is never edited after it is created; a new result is a new `Player`, and
`Leaderboard.updateLeaderboard()` re-sorts the list. Validation and avatar
resolution happen in `PlayerActivity` before the constructor is called.

### `Leaderboard`

| Diagram member | Implementation |
| --- | --- |
| `- leaderboardInstance : Leaderboard` | `private static Leaderboard leaderboardInstance;` — the single lazily created instance. |
| `- leaderboard : ArrayList<Player>` | `private final ArrayList<Player> leaderboard;` — created empty in the private constructor and kept in descending score order. |
| `- MAX_LEADERBOARD_SIZE : int` | `private static final int MAX_LEADERBOARD_SIZE = 5;`. |
| `- Leaderboard()` | `private Leaderboard() { leaderboard = new ArrayList<>(); }`. |
| `+ getInstance() : Leaderboard` | `public static synchronized Leaderboard getInstance()` — creates the instance on first access and returns it thereafter. |
| `+ updateLeaderboard(newPlayer: Player)` | Ignores `null`; adds the player; sorts with `Collections.sort(leaderboard, (first, second) -> Integer.compare(second.getPlayerScore(), first.getPlayerScore()))`; removes the last element while the size exceeds five. |
| `+ getLeaderboard() : ArrayList<Player>` | Returns the internal list (not a copy) in rank order. `LeaderboardActivity` only reads it. |

Two ordering details follow from the implementation:

- **Descending order.** The comparator compares the second score with the first, so
  the higher score sorts first.
- **Ties.** `Collections.sort` is a stable sort (TimSort), so players with equal
  scores keep the order in which they were added: the older submission ranks ahead
  of the newer one. Because the new player is appended before sorting and the list
  is trimmed from the end, a new score equal to the current fifth place does not
  displace it; only a strictly higher score pushes the previous fifth out. This is
  the behaviour described and asserted in `LeaderboardTest`.

## Additions and decisions beyond the class diagram

The implementation follows the diagram's classes, fields, constructors and method
signatures. The following additions were needed to make the app behave correctly on
Android; where an addition affects observable behaviour, the README mentions it too.

1. **Lifecycle cleanup — `GameLogic.stopGame()` and `GameActivity.onDestroy()`.**
   The class diagram has no `onDestroy` and no `stopGame`. Without them, pressing
   Back during a round would destroy `GameActivity` while the `Handler` loop and the
   `CountDownTimer` were still pending; the timer's `onFinish` could then try to open
   `PlayerActivity` from a dead activity. `GameActivity.onDestroy()` now calls
   `gameLogic.stopGame()`. `stopGame()` sets `isGameRunning = false` first (so any
   callback that still slips through hits the `!isGameRunning` guards in `onTick`
   and `onFinish`), removes `moleRunnable` from the `Handler`, hides the current
   mole, and cancels and clears `gameTimer`. It is idempotent and safe to call after
   a normal round has finished (when `GameActivity` is destroyed by `finish()`).
   `openPlayerScreen()` additionally checks `!activity.isFinishing()` and
   `!activity.isDestroyed()` before starting `PlayerActivity`.
2. **Timing constants are `static final`.** The diagram shows `MOLE_DISPLAY_TIME`
   and `GAME_DURATION` as private instance fields; the implementation declares them
   `private static final long` with the values `1000L` (mole display / loop delay)
   and `30000L` (round length). `TIMER_INTERVAL = 1000L` and `NO_MOLE = -1` are
   additional private constants used for the countdown tick and the "no mole"
   sentinel. `Leaderboard`'s `MAX_LEADERBOARD_SIZE` is likewise
   `private static final int = 5` rather than an instance field. Making these
   constants static keeps one copy per class; none of them is part of the public API.
3. **Timer label text.** The layout keeps the wireframe's default text
   `Timer: 0` (and `Score: 0`), but the runtime label uses the brief screenshot's
   format `Time: N`, defined once as `timer_label` in `strings.xml`. `startGame()`
   calls `updateTimerText()` before the first frame, so the first drawn value is
   `Time: 30`.
4. **New private helpers.** `GameLogic` adds `updateTimerText()` and
   `openPlayerScreen()`; `PlayerActivity` adds `getSelectedAvatar()`. The diagram's
   `startMoleLoop`, `stopMoleLoop`, `showMole`, `hideMole` and `updateScoreText`
   remain `private` with the same signatures.
5. **Score hand-off extra.** `PlayerActivity.EXTRA_FINAL_SCORE` is a public
   constant (not in the diagram) shared between `GameLogic` and `PlayerActivity`.
6. **Radio button and row IDs.** `rb_grey` … `rb_pink` and
   `row_leaderboard_1` … `row_leaderboard_5` are new IDs in the layouts; the
   supplied wireframes name only the group and the per-row avatar/name/score
   views. Banner, title, button and heading IDs are also new and were added so
   every view the code touches has a stable ID.
7. **`iv_without_mole_02`.** The GameActivity wireframe labels the top-middle hole
   `v_without_mole_02` while `iv_without_mole_01` and `iv_without_mole_03` use the
   `iv_` prefix. The implementation uses `iv_without_mole_02` so all nine holes
   follow the same naming scheme; the grid order is 01–03 (top row), 04–06 (middle
   row), 07–09 (bottom row).
8. **Immutability.** `Mole`'s and `Player`'s fields are `final`, and so are the
   shared `GameLogic` references (`moles`, `scoreTextView`, `timerTextView`,
   `context`, `moleHandler`, `moleRunnable`, `random`). The mutable round state
   (`currentScore`, `timeRemaining`, `currentMoleIndex`, `isGameRunning`) and the
   replaceable `gameTimer` are not final.
9. **Hole listeners are installed in the constructor.** The class diagram does not
   show the click listeners. Each hole's `OnClickListener` is created in the
   `GameLogic` constructor so that it can close over its own `Mole`; the XML
   `android:onClick` attribute is used only for the menu buttons and the Submit
   button, where the target method lives on the activity. The avatar radio buttons
   have no listeners; the checked button is read from `rg_avatar` when Submit is
   tapped.
10. **`getLeaderboard()` returns the live list.** The diagram's return type is
    `ArrayList<Player>`, and the implementation returns the internal list directly
    rather than a copy. `LeaderboardActivity` only reads it; this keeps the diagram's
    signature exact and avoids an extra allocation. It does mean callers must not
    modify the returned list.
11. **Leaderboard rows are static.** The optional bonus (`ListView` with a custom
    `ArrayAdapter`) is not implemented. The layout is the five fixed rows from the
    wireframe; unused rows are hidden with `View.GONE`.
12. **Back-stack flags live in the manifest.** `android:noHistory="true"` on
    `GameActivity`, `PlayerActivity` and `LeaderboardActivity`, the portrait lock on
    all four activities, and the explicit `finish()` calls are behaviour required by
    the state diagram/brief rather than members of the class diagram.

## XML layout mapping

Every layout keeps the wireframe's structure, weights and visual attributes. The
tables below record the names used in the diagram, the IDs actually present in the
XML, and any small additions (IDs, content descriptions, input attributes) that the
wireframes do not show.

### `activity_main.xml`

| Wireframe | Implementation |
| --- | --- |
| Root vertical `LinearLayout`, white, match/match | Same: `android:orientation="vertical"`, `android:background="@color/white"`. |
| `ImageView`, weight 8, `img_wackamole_banner`, `centerInside` | `iv_main_banner`, 0dp height, weight 8, `centerInside`, `src="@drawable/img_wackamole_banner"`, `contentDescription="@string/banner_content_description"`. |
| Two `ConstraintLayout`s, weight 2, margin 20dp | Same, one around each button. |
| `Button` "Play Game", Large, `onClick="onClickPlay"` | `btn_play`, `onClick="onClickPlay"`, `textAllCaps="false"`, `textAppearance` Large, centred top/bottom in its container. |
| `Button` "Leaderboard", Large, `onClick="onClickLeaderboard"` | `btn_leaderboard`, `onClick="onClickLeaderboard"`, otherwise identical. |

### `activity_game.xml`

| Wireframe | Implementation |
| --- | --- |
| Root vertical `LinearLayout`, white | Same. |
| Header `LinearLayout`, weight 1, vertical | Same; holds the logo and the timer/score row. The three grid rows plus this header are four equal-weight direct children, so the board takes three quarters of the height. |
| `ImageView`, weight 3, `img_wakamole_text`, `centerInside`, `paddingTop = 20dp` | `iv_game_banner`, match width / 0dp height / weight 3, `src="@drawable/img_wakamole_text"`, `paddingTop="20dp"`, `centerInside`, `contentDescription`. |
| Horizontal `LinearLayout`, `wrap_content` | Same. |
| `TextView` `tv_timer_text`, weight 1, `AppCompat.Title`, `gravity=center`, text "Timer: 0" | Same; the default placeholder text is replaced at runtime with `Time: N`. |
| `TextView` `tv_score_text`, weight 1, `AppCompat.Title`, `gravity=center`, text "Score: 0" | Same; replaced at runtime with `Score: N`. |
| Three row `LinearLayout`s, weight 1, horizontal; `ImageView`s `iv_without_mole_01` … `_09`, weight 1, padding 2dp, `centerInside`, `img_without_mole` | Same, in grid order 01–03 / 04–06 / 07–09; `layout_height="match_parent"`, `layout_width="0dp"`. |

### `activity_player.xml`

| Wireframe | Implementation |
| --- | --- |
| Root vertical `LinearLayout`, white | Same. |
| `ImageView`, weight 1, `img_wakamole_text`, `centerInside` | `iv_player_banner`, 0dp height, weight 1, `centerInside`, `contentDescription`. |
| `TextView` `tv_playerscore`, weight 1, bottom gravity, centred, purple, Headline | Same; `textAlignment="center"`, `textColor="@color/purple"`. |
| Name/heading `LinearLayout`, weight 1, margin 20dp, `gravity=center_vertical`, vertical | Same, with one deliberate change: `layout_height="wrap_content"` instead of the wireframe's `0dp` (see below). |
| `EditText` `et_playername`, `hint="Enter name"`, Large | Same, plus `inputType="textPersonName"`, `maxLines="1"`, `importantForAutofill="no"`. |
| `TextView` "Avatar Colour", purple, Headline | `tv_avatar_heading`, same appearance. |
| Avatar-choice `LinearLayout`, weight 6, margin 20dp, `gravity=center_vertical`, vertical | Same. |
| `RadioGroup` `rg_avatar`, vertical; six `RadioButton`s Grey/Blue/Orange/Green/Purple/Pink, Large | Same; the buttons have the new IDs `rb_grey`, `rb_blue`, `rb_orange`, `rb_green`, `rb_purple`, `rb_pink`. |
| Submit `ConstraintLayout`, weight 2, padding 20dp | Same, holding `btn_submit`. |
| `Button` "Submit", Large, `onClick="onclickSubmit"` | Same (`btn_submit`, `textAllCaps="false"`, centred top/bottom). |

**Deliberate layout change.** The wireframe gives the name/heading section
`layout_height="0dp"` with weight 1. That leaves the section 1/11 of the screen
high, and with the 20dp margins and the EditText plus the heading it can clip on
short screens. The XML uses `layout_height="wrap_content"` with the same weight, so
the section is first measured at its content height and then receives its share of
the remaining space; it can therefore never be shorter than the EditText plus the
heading. The other attributes (margin, gravity, orientation) match the wireframe.
All the other sections use the wireframe's weights 1 / 1 / 1 / 6 / 2.

### `activity_leaderboard.xml`

| Wireframe | Implementation |
| --- | --- |
| Root vertical `LinearLayout`, white | Same. |
| `ImageView`, weight 1, `img_wakamole_text`, `centerInside` | `iv_leaderboard_banner`, same. |
| `TextView` "Leaderboard", weight 1, centred, purple, Headline | `tv_leaderboard_title`, same. |
| List container, weight 9, margin 20dp, vertical | Same. |
| Five row `LinearLayout`s, `wrap_content`, `marginTop=10dp`, horizontal | Five rows with the new IDs `row_leaderboard_1` … `row_leaderboard_5`, plus `gravity="center_vertical"` so the avatar, label and score sit on one line. |
| `ImageView` `iv_leaderboard_avatar1` … `_5`, weight 1, height `match_parent` | Same; `contentDescription="@string/avatar_content_description"`, `centerInside`; the drawable is set at runtime. |
| `TextView` `tv_leaderboard_name1` … `_5`, weight 3, Medium, padding 0dp | Same; text set to `<name> scored:`. |
| `TextView` `tv_leaderboard_score1` … `_5`, weight 2, Medium, padding 10dp | Same; text set to the score. |

Rows are `View.VISIBLE` while they hold a player and `View.GONE` otherwise, so a
new or short leaderboard shows no blank entries.

## Resources, theme and manifest

- **Drawables.** `img_wackamole_banner` is the main-menu banner (hammer and mole
  logo plus the wordmark). `img_wakamole_text` is the wordmark used at the top of
  the game, player and leaderboard screens. `img_without_mole` is the empty green
  hole and `img_with_mole` is the hole with the mole up; `Mole.setVisible()` swaps
  between them. The six `img_{grey,blue,orange,green,purple,pink}_mole` files are the
  avatar choices. All of these were supplied with the assignment; the
  `mipmap-*` launcher icons are the scaffold's icons.
- **Strings.** All user-visible text is in `strings.xml`: `Time: %1$d`,
  `Score: %1$d`, `%1$s scored:`, `Please enter your name`, the six colour names,
  button labels, hints and content descriptions. The only literal UI text in the
  layouts is the wireframes' default `Timer: 0` and `Score: 0` placeholders, which
  are replaced before the first frame.
- **Theme.** `Theme.WhackAMole` extends `Theme.Material3.Light.NoActionBar`;
  each screen draws its own banner and titles, so there is no action bar. The
  primary colour is `@color/purple` (`#6750A4`, the brief's purple), primary
  on-colour white, white window background, purple status bar with light icons,
  white navigation bar with dark icons, and `forceDarkAllowed=false` so the light
  artwork is not auto-darkened. `@color/purple_dark` (`#4F378B`) is defined in
  `colors.xml` but not referenced by the theme.
- **Manifest.** `MainActivity` is the launcher (`MAIN`/`LAUNCHER`) and exported;
  the other three activities are not exported and are declared
  `android:noHistory="true"`. All four set `android:screenOrientation="portrait"`.
  The application uses `@style/Theme.WhackAMole`, the project's standard launcher
  icons (`mipmap-*/ic_launcher*.png`), the `Whack-a-Mole` label,
  `allowBackup="true"` and `supportsRtl="true"`.

## Lifecycle and navigation details

- **Normal round end.** `onFinish()` sets `isGameRunning = false`, stops the mole
  loop, hides the mole and calls `openPlayerScreen()`, which starts
  `PlayerActivity` with the score and calls `GameActivity.finish()`. The back stack
  is `[MainActivity, PlayerActivity]`; Back from the player form returns to the
  menu, not to the finished round.
- **Back during a round.** `GameActivity` is destroyed, `onDestroy()` calls
  `stopGame()`, and the game's clocks are cancelled. The state diagram's
  "Back button clicked" arrow from `GameActivity` to `MainActivity` is realised by
  the activity being finished/removed (`noHistory`) and the menu activity being
  underneath it.
- **Submit.** A valid submit adds the `Player` to the singleton, starts
  `LeaderboardActivity` and calls `PlayerActivity.finish()`. Back from the
  leaderboard therefore lands on the menu. An invalid submit changes nothing and
  shows the toast; the player can correct the name and submit again.
- **Back from the leaderboard.** Whether the leaderboard was opened from the menu
  or reached after a round, `noHistory` removes it and Back returns to
  `MainActivity`.
- **Home / background.** Pressing Home (or switching apps) stops but does not
  destroy `GameActivity`, and neither `onStop` nor `onPause` cancels the clocks.
  The `Handler` and `CountDownTimer` therefore keep running (the main thread keeps
  delivering them while the process is alive), and if the round finishes while the
  app is in the background, `PlayerActivity` is started and `GameActivity`
  finishes. The screen the user returns to is then the player form, not the board.
  Pressing Back is the path that cancels the clocks. No extra background handling
  is added; the clocks belong to the round, not to the forward navigation.
- **Portrait only.** All activities are locked to portrait, so the round is not
  recreated by a rotation and no state has to be saved across configuration
  changes.

## Testing

`app/src/test/java/compx202/assignmenttwo/LeaderboardTest.java` is a local JUnit 4
test of the model layer (`Leaderboard` and `Player`), run on the JVM by
`gradlew testDebugUnitTest`. It does not need a device or emulator. These are the
behaviours this implementation relies on and that the tests pin down:

- `Leaderboard.getInstance()` returns the same object every time; the board starts
  empty after being cleared.
- `Player` stores its name, score and avatar; the tests pass a `null` avatar because
  the drawable is not under test.
- `updateLeaderboard` appends the player, sorts descending, and keeps only five.
  A new high score enters at the top and the former fifth falls off; a new score
  equal to or lower than the fifth place on a full board is discarded.
- Equal scores keep insertion order (stable sort); players with the same name are
  kept as separate entries; zero and negative scores sort correctly; a `null`
  player is ignored.
- `getLeaderboard()` returns the live shared `ArrayList`, so `LeaderboardActivity`
  reads exactly what `PlayerActivity` submitted.

There are no instrumentation tests. The interactive parts (timer, mole loop,
scoring, validation, navigation and row visibility) are not covered by automated
tests; `README.md` and this document describe the behaviour to check in the running
app.

Verification: `assembleDebug` built the debug APK and `LeaderboardTest` passed 14/14
on the JVM. No emulator or device run was available in the verification environment,
so the interactive behaviour was checked by code review and unit tests rather than
on-device, and no captures from this build are included.


