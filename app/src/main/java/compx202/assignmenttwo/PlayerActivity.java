package compx202.assignmenttwo;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * The result screen, shown when the 30 second round finishes.
 *
 * <p>It displays the score handed over by {@link GameActivity}, lets the
 * player type a name and pick an avatar colour, then stores the result in the
 * shared {@link Leaderboard} and opens the leaderboard.</p>
 */
public class PlayerActivity extends AppCompatActivity {

    /** Intent extra carrying the player's final score from the game. */
    public static final String EXTRA_FINAL_SCORE =
            "compx202.assignmenttwo.EXTRA_FINAL_SCORE";

    /** Shows "Score: N" at the top of the screen. */
    private TextView tv_playerscore;

    /** The name the player types in. */
    private EditText et_playername;

    /** The group of six avatar colour radio buttons. */
    private RadioGroup rg_avatar;

    /** The score reached in the round, read from the intent. */
    private int finalScore;

    /** The shared leaderboard the submitted result is added to. */
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        // Look up the views that the activity interacts with.
        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        // There is only ever one leaderboard for the whole app.
        leaderboardInstance = Leaderboard.getInstance();

        // The score was passed in by GameActivity; 0 is a safe default if the
        // screen is ever opened without it.
        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText(getString(R.string.score_label, finalScore));
    }

    /**
     * "Submit" button clicked: validate the name, save the player's result and
     * move on to the leaderboard.
     *
     * @param view the clicked button (required by {@code android:onClick})
     */
    public void onclickSubmit(View view) {
        // Trim first so that a name made only of spaces does not count.
        String playerName = et_playername.getText().toString().trim();
        if (playerName.isEmpty()) {
            Toast.makeText(this, R.string.error_name_required, Toast.LENGTH_SHORT).show();
            et_playername.requestFocus();
            return;
        }

        Player player = new Player(playerName, getSelectedAvatar(), finalScore);
        leaderboardInstance.updateLeaderboard(player);

        // The state diagram goes straight to the leaderboard; the result
        // screen is finished so Back from the leaderboard returns to the menu.
        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }

    /**
     * Maps the checked radio button to its avatar drawable. Grey (or nothing
     * selected) is the default avatar.
     *
     * @return the drawable for the selected avatar colour
     */
    private Drawable getSelectedAvatar() {
        int checkedId = rg_avatar.getCheckedRadioButtonId();
        int avatarDrawableId;
        if (checkedId == R.id.rb_blue) {
            avatarDrawableId = R.drawable.img_blue_mole;
        } else if (checkedId == R.id.rb_orange) {
            avatarDrawableId = R.drawable.img_orange_mole;
        } else if (checkedId == R.id.rb_green) {
            avatarDrawableId = R.drawable.img_green_mole;
        } else if (checkedId == R.id.rb_purple) {
            avatarDrawableId = R.drawable.img_purple_mole;
        } else if (checkedId == R.id.rb_pink) {
            avatarDrawableId = R.drawable.img_pink_mole;
        } else {
            // rb_grey, or nothing selected: the default avatar.
            avatarDrawableId = R.drawable.img_grey_mole;
        }
        return ContextCompat.getDrawable(this, avatarDrawableId);
    }
}
