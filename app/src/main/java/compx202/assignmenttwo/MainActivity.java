package compx202.assignmenttwo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * The main menu, and the app's launcher screen.
 *
 * <p>Two buttons (wired up through {@code android:onClick} in
 * activity_main.xml) take the player to the game or straight to the
 * leaderboard. This activity keeps no state of its own.</p>
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /**
     * "Play Game" button clicked: open the game screen.
     *
     * @param view the clicked button (required by {@code android:onClick})
     */
    public void onClickPlay(View view) {
        startActivity(new Intent(this, GameActivity.class));
    }

    /**
     * "Leaderboard" button clicked: open the leaderboard screen.
     *
     * @param view the clicked button (required by {@code android:onClick})
     */
    public void onClickLeaderboard(View view) {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
