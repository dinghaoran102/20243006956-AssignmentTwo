package compx202.assignmenttwo;

import android.graphics.drawable.Drawable;

/**
 * A single leaderboard entry.
 *
 * <p>A player is immutable: the name, the chosen avatar and the score are
 * fixed when the player submits the result form. The leaderboard therefore
 * only needs getters, never setters.</p>
 */
public class Player {

    /** The name the player entered (already trimmed). */
    private final String playerName;

    /** The avatar image that matches the radio button the player selected. */
    private final Drawable playerAvatar;

    /** The score the player reached in the round. */
    private final int playerScore;

    /**
     * Creates a leaderboard entry.
     *
     * @param name   the player's name
     * @param avatar the player's chosen avatar
     * @param score  the player's final score
     */
    public Player(String name, Drawable avatar, int score) {
        this.playerName = name;
        this.playerAvatar = avatar;
        this.playerScore = score;
    }

    /**
     * @return the player's name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * @return the player's avatar
     */
    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    /**
     * @return the player's final score
     */
    public int getPlayerScore() {
        return playerScore;
    }
}
