package compx202.assignmenttwo;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * The game screen.
 *
 * <p>Collects the nine holes in grid order and hands the rules to a single
 * {@link GameLogic}, which starts the countdown and the mole loop immediately.
 * The activity itself only builds the board and cleans up when the screen is
 * destroyed.</p>
 */
public class GameActivity extends AppCompatActivity {

    /** Rules, timer and mole loop for the current round. */
    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        int[] moleViewIds = {
                R.id.iv_without_mole_01, R.id.iv_without_mole_02,
                R.id.iv_without_mole_03, R.id.iv_without_mole_04,
                R.id.iv_without_mole_05, R.id.iv_without_mole_06,
                R.id.iv_without_mole_07, R.id.iv_without_mole_08,
                R.id.iv_without_mole_09
        };

        ArrayList<ImageView> moleViews = new ArrayList<>();
        for (int moleViewId : moleViewIds) {
            moleViews.add(findViewById(moleViewId));
        }

        TextView scoreText = findViewById(R.id.tv_score_text);
        TextView timerText = findViewById(R.id.tv_timer_text);

        gameLogic = new GameLogic(this, moleViews, scoreText, timerText);
        gameLogic.startGame();
    }

    @Override
    protected void onDestroy() {
        // Covers pressing Back before the round ends: without this the
        // Handler and CountDownTimer could keep firing after the screen is
        // gone and try to open the player screen from a dead activity.
        if (gameLogic != null) {
            gameLogic.stopGame();
        }
        super.onDestroy();
    }
}
