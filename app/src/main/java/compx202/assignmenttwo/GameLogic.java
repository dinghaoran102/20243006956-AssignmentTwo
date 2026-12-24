package compx202.assignmenttwo;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Owns the rules and timing of one 30-second Whack-a-Mole round.
 *
 * <p>{@link GameActivity} creates a single instance, hands it the nine hole
 * views plus the timer and score labels, and then calls {@link #startGame()}.
 * This class drives both clocks: a {@link CountDownTimer} ends the round after
 * {@link #GAME_DURATION} milliseconds, while a {@link Handler} loop moves the
 * mole to a new random hole every {@link #MOLE_DISPLAY_TIME} milliseconds.
 * Clicks on the holes are handled here so a point can only be scored while the
 * game is running and a mole is actually visible.</p>
 */
public class GameLogic {

    /** How long each mole stays up before moving, in milliseconds. */
    private static final long MOLE_DISPLAY_TIME = 1000L;

    /** Total length of one round, in milliseconds. */
    private static final long GAME_DURATION = 30000L;

    /** Countdown interval, in milliseconds. */
    private static final long TIMER_INTERVAL = 1000L;

    /** No mole is showing. */
    private static final int NO_MOLE = -1;

    /** Points scored in the round currently being played. */
    private int currentScore;

    /** Whole seconds left in the round. */
    private int timeRemaining;

    /** Position of the mole that is up, or {@link #NO_MOLE}. */
    private int currentMoleIndex;

    /** Schedules the repeating mole loop on the main thread. */
    private final Handler moleHandler;

    /** The task that moves the mole to a new hole. */
    private final Runnable moleRunnable;

    /** Counts the round down and opens the player screen at zero. */
    private CountDownTimer gameTimer;

    /** Picks the next hole. */
    private final Random random;

    /** The nine holes of the board, in grid order. */
    private final ArrayList<Mole> moles;

    /** Label showing the current score. */
    private final TextView scoreTextView;

    /** Label showing the seconds left. */
    private final TextView timerTextView;

    /** True while the round is running. */
    private boolean isGameRunning;

    /** Activity context used to reach the player screen when the round ends. */
    private final Context context;

    /**
     * Builds the game and wires a click listener to every hole.
     *
     * @param context    activity that owns this game
     * @param moleViews  the nine hole views, in grid order
     * @param scoreText  label that displays the score
     * @param timerText  label that displays the time left
     */
    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        this.random = new Random();
        this.moles = new ArrayList<>();
        this.moleHandler = new Handler(Looper.getMainLooper());

        for (int i = 0; i < moleViews.size(); i++) {
            final Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);

            // A tap only scores when the game is running and this particular
            // hole is showing its mole. Tapping an empty hole is ignored.
            mole.getImageView().setOnClickListener(view -> {
                if (isGameRunning && mole.isVisible()) {
                    currentScore++;
                    hideMole();
                    updateScoreText();
                }
            });
        }

        this.moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning || moles.isEmpty()) {
                    return;
                }

                int previousIndex = currentMoleIndex;
                hideMole();

                int nextIndex = random.nextInt(moles.size());
                // Avoid leaving the mole where it just was, which would look
                // like nothing happened for a second.
                while (moles.size() > 1 && nextIndex == previousIndex) {
                    nextIndex = random.nextInt(moles.size());
                }
                showMole(nextIndex);

                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
    }

    /**
     * Resets the score and labels, then starts the countdown and mole loop.
     */
    public void startGame() {
        if (isGameRunning) {
            return;
        }

        currentScore = 0;
        currentMoleIndex = NO_MOLE;
        timeRemaining = (int) (GAME_DURATION / 1000L);
        isGameRunning = true;
        for (Mole mole : moles) {
            mole.setVisible(false);
        }

        updateScoreText();
        updateTimerText();
        startTimer();
        startMoleLoop();
    }

    /**
     * Starts (or restarts) the 30-second countdown.
     */
    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }

        gameTimer = new CountDownTimer(GAME_DURATION, TIMER_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (!isGameRunning) {
                    return;
                }
                timeRemaining = (int) (millisUntilFinished / 1000L);
                updateTimerText();
            }

            @Override
            public void onFinish() {
                // A cancelled timer can still deliver its last callback; only
                // a round that is genuinely still running may navigate away.
                if (!isGameRunning) {
                    return;
                }
                timeRemaining = 0;
                updateTimerText();
                isGameRunning = false;
                stopMoleLoop();
                hideMole();
                gameTimer = null;
                openPlayerScreen();
            }
        }.start();
    }

    /**
     * Pops the first mole up immediately and queues the repeating loop.
     */
    private void startMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        moleHandler.post(moleRunnable);
    }

    /**
     * Removes any pending mole move.
     */
    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    /**
     * Shows the mole in one hole and remembers where it is.
     *
     * @param index hole to use, 0 to 8
     */
    private void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        hideMole();
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    /**
     * Hides the mole that is currently up, if any.
     */
    private void hideMole() {
        if (currentMoleIndex >= 0 && currentMoleIndex < moles.size()) {
            moles.get(currentMoleIndex).setVisible(false);
        }
        currentMoleIndex = NO_MOLE;
    }

    /**
     * Writes the current score into the score label.
     */
    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_label, currentScore));
    }

    /**
     * Writes the seconds left into the timer label.
     */
    private void updateTimerText() {
        timerTextView.setText(context.getString(R.string.timer_label, timeRemaining));
    }

    /**
     * Stops the clocks and hides the mole.
     *
     * <p>Called when the player leaves the game early (for example with the
     * Back button) so that no timer or handler callback can outlive the
     * activity. It is safe to call more than once and after a normal finish.</p>
     */
    public void stopGame() {
        isGameRunning = false;
        stopMoleLoop();
        hideMole();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    /**
     * Opens the player screen with the final score and removes the finished
     * game from the back stack.
     */
    private void openPlayerScreen() {
        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.startActivity(intent);
                activity.finish();
            }
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }
}
