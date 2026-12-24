package compx202.assignmenttwo;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * The leaderboard screen.
 *
 * <p>Reads the shared {@link Leaderboard} and fills the five rows of
 * activity_leaderboard.xml in rank order: avatar, "&lt;name&gt; scored:" and
 * the score. Rows that have no player yet are hidden so that an empty or
 * short board shows no blank entries.</p>
 */
public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        // The five rows and the views inside them, in rank order.
        int[] rowIds = {
                R.id.row_leaderboard_1, R.id.row_leaderboard_2,
                R.id.row_leaderboard_3, R.id.row_leaderboard_4,
                R.id.row_leaderboard_5
        };
        int[] avatarIds = {
                R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3, R.id.iv_leaderboard_avatar4,
                R.id.iv_leaderboard_avatar5
        };
        int[] nameIds = {
                R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3, R.id.tv_leaderboard_name4,
                R.id.tv_leaderboard_name5
        };
        int[] scoreIds = {
                R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3, R.id.tv_leaderboard_score4,
                R.id.tv_leaderboard_score5
        };

        // The leaderboard is already sorted from highest to lowest score.
        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();

        for (int i = 0; i < rowIds.length; i++) {
            View row = findViewById(rowIds[i]);
            if (i < players.size()) {
                Player player = players.get(i);

                ImageView avatar = findViewById(avatarIds[i]);
                TextView name = findViewById(nameIds[i]);
                TextView score = findViewById(scoreIds[i]);

                avatar.setImageDrawable(player.getPlayerAvatar());
                // e.g. "Judy scored:"
                name.setText(getString(R.string.leaderboard_entry, player.getPlayerName()));
                score.setText(String.valueOf(player.getPlayerScore()));

                row.setVisibility(View.VISIBLE);
            } else {
                // No player for this rank: hide the whole row.
                row.setVisibility(View.GONE);
            }
        }
    }
}
