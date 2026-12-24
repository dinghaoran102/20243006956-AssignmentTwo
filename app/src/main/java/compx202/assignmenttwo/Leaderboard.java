package compx202.assignmenttwo;

import java.util.ArrayList;
import java.util.Collections;

/**
 * The application-wide leaderboard of the five best scores.
 *
 * <p>Only one leaderboard exists while the app is running (singleton), so the
 * result stored by {@link PlayerActivity} is the same list that
 * {@link LeaderboardActivity} reads. The constructor is private and the only
 * way to obtain the object is {@link #getInstance()}.</p>
 */
public class Leaderboard {

    /** The maximum number of scores the leaderboard keeps. */
    private static final int MAX_LEADERBOARD_SIZE = 5;

    /** The single leaderboard instance, created on first use. */
    private static Leaderboard leaderboardInstance;

    /** The players, kept in descending score order. */
    private final ArrayList<Player> leaderboard;

    /**
     * Private constructor: use {@link #getInstance()} instead.
     */
    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    /**
     * Returns the single leaderboard instance, creating it on first access.
     *
     * @return the shared leaderboard
     */
    public static synchronized Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Adds a new player's result, sorts the board from highest to lowest
     * score and trims it to the top {@value #MAX_LEADERBOARD_SIZE}.
     *
     * <p>{@link Collections#sort} is a stable sort, so players with equal
     * scores stay in the order they were added: the newer player finishes
     * after the older one.</p>
     *
     * @param newPlayer the result to add
     */
    public void updateLeaderboard(Player newPlayer) {
        if (newPlayer == null) {
            return;
        }

        leaderboard.add(newPlayer);
        // Descending order: the higher score comes first.
        Collections.sort(leaderboard,
                (first, second) -> Integer.compare(second.getPlayerScore(), first.getPlayerScore()));

        // Drop the lowest scores until only the top five remain.
        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    /**
     * Returns the board in rank order (highest score first).
     *
     * @return the list of players currently on the leaderboard
     */
    public ArrayList<Player> getLeaderboard() {
        return leaderboard;
    }
}
