package compx202.assignmenttwo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link Leaderboard} and {@link Player}.
 *
 * <p>{@link Leaderboard} is a process-wide singleton, so {@link #setUp()}
 * clears the shared list before every test to keep the tests independent.</p>
 */
public class LeaderboardTest {

    private Leaderboard leaderboard;

    @Before
    public void setUp() {
        leaderboard = Leaderboard.getInstance();
        leaderboard.getLeaderboard().clear();
    }

    /** Convenience helper: a player with a null avatar (not needed for ordering). */
    private static Player player(String name, int score) {
        return new Player(name, null, score);
    }

    private static List<String> names(Leaderboard board) {
        List<String> result = new ArrayList<>();
        for (Player player : board.getLeaderboard()) {
            result.add(player.getPlayerName());
        }
        return result;
    }

    private static List<Integer> scores(Leaderboard board) {
        List<Integer> result = new ArrayList<>();
        for (Player player : board.getLeaderboard()) {
            result.add(player.getPlayerScore());
        }
        return result;
    }

    @Test
    public void getInstanceAlwaysReturnsTheSameSingleton() {
        assertNotNull(leaderboard);
        assertSame(leaderboard, Leaderboard.getInstance());
        assertSame(Leaderboard.getInstance(), Leaderboard.getInstance());
    }

    @Test
    public void newLeaderboardIsEmpty() {
        assertTrue("a cleared board should have no players", leaderboard.getLeaderboard().isEmpty());
    }

    @Test
    public void playerStoresItsNameScoreAndAvatar() {
        Player player = new Player("Judy", null, 42);

        assertEquals("Judy", player.getPlayerName());
        assertEquals(42, player.getPlayerScore());
        assertNull("a null avatar must be accepted by Player", player.getPlayerAvatar());
    }

    @Test
    public void updateLeaderboardAddsAPlayer() {
        Player judy = player("Judy", 16);
        leaderboard.updateLeaderboard(judy);

        assertEquals(1, leaderboard.getLeaderboard().size());
        assertSame("the stored player should be the same object", judy,
                leaderboard.getLeaderboard().get(0));
    }

    @Test
    public void updateLeaderboardSortsDescendingByScore() {
        leaderboard.updateLeaderboard(player("Low", 3));
        leaderboard.updateLeaderboard(player("High", 16));
        leaderboard.updateLeaderboard(player("Middle", 7));

        assertEquals(Arrays.asList(16, 7, 3), scores(leaderboard));
        assertEquals(Arrays.asList("High", "Middle", "Low"), names(leaderboard));
    }

    @Test
    public void updateLeaderboardKeepsOnlyTheTopFiveScores() {
        int[] input = {3, 18, 7, 11, 1, 16, 9};
        String[] inputNames = {"A", "B", "C", "D", "E", "F", "G"};
        for (int i = 0; i < input.length; i++) {
            leaderboard.updateLeaderboard(player(inputNames[i], input[i]));
        }

        assertEquals("only five scores may be kept", 5, leaderboard.getLeaderboard().size());
        assertEquals(Arrays.asList(18, 16, 11, 9, 7), scores(leaderboard));
        assertEquals(Arrays.asList("B", "F", "D", "G", "C"), names(leaderboard));
    }

    @Test
    public void aNewHighScoreIsInsertedAtTheTopAndTheLowestFallsOff() {
        leaderboard.updateLeaderboard(player("A", 10));
        leaderboard.updateLeaderboard(player("B", 8));
        leaderboard.updateLeaderboard(player("C", 6));
        leaderboard.updateLeaderboard(player("D", 4));
        leaderboard.updateLeaderboard(player("E", 2));

        leaderboard.updateLeaderboard(player("New", 100));

        assertEquals(5, leaderboard.getLeaderboard().size());
        assertEquals(Arrays.asList("New", "A", "B", "C", "D"), names(leaderboard));
        assertEquals(Arrays.asList(100, 10, 8, 6, 4), scores(leaderboard));
    }

    @Test
    public void aNewLowScoreOnAFullBoardIsDiscarded() {
        leaderboard.updateLeaderboard(player("A", 10));
        leaderboard.updateLeaderboard(player("B", 8));
        leaderboard.updateLeaderboard(player("C", 6));
        leaderboard.updateLeaderboard(player("D", 4));
        leaderboard.updateLeaderboard(player("E", 2));

        leaderboard.updateLeaderboard(player("Late", 1));

        assertEquals(5, leaderboard.getLeaderboard().size());
        assertEquals(Arrays.asList("A", "B", "C", "D", "E"), names(leaderboard));
        assertEquals(Arrays.asList(10, 8, 6, 4, 2), scores(leaderboard));
    }

    @Test
    public void everyNewResultWithTheSameNameIsKeptAsASeparateEntry() {
        leaderboard.updateLeaderboard(player("Judy", 5));
        leaderboard.updateLeaderboard(player("Judy", 9));

        assertEquals(2, leaderboard.getLeaderboard().size());
        assertEquals(Arrays.asList(9, 5), scores(leaderboard));
    }

    @Test
    public void equalScoresKeepInsertionOrder() {
        leaderboard.updateLeaderboard(player("First", 7));
        leaderboard.updateLeaderboard(player("Second", 7));
        leaderboard.updateLeaderboard(player("Third", 7));

        // Documented behaviour: the sort is stable, so ties stay in the order
        // the results were submitted.
        assertEquals(Arrays.asList("First", "Second", "Third"), names(leaderboard));
    }

    @Test
    public void boardSmallerThanFiveKeepsEveryPlayerInOrder() {
        leaderboard.updateLeaderboard(player("One", 1));
        leaderboard.updateLeaderboard(player("Two", 2));

        assertEquals(2, leaderboard.getLeaderboard().size());
        assertEquals(Arrays.asList("Two", "One"), names(leaderboard));
    }

    @Test
    public void zeroAndNegativeScoresAreAllowedAndStillSorted() {
        leaderboard.updateLeaderboard(player("Zero", 0));
        leaderboard.updateLeaderboard(player("Negative", -3));
        leaderboard.updateLeaderboard(player("Positive", 2));

        assertEquals(Arrays.asList(2, 0, -3), scores(leaderboard));
    }

    @Test
    public void updateLeaderboardIgnoresANullPlayer() {
        leaderboard.updateLeaderboard(player("A", 5));
        leaderboard.updateLeaderboard(null);

        assertEquals(1, leaderboard.getLeaderboard().size());
        assertEquals("A", leaderboard.getLeaderboard().get(0).getPlayerName());
    }

    @Test
    public void getLeaderboardReturnsTheLiveSharedList() {
        leaderboard.updateLeaderboard(player("A", 5));
        ArrayList<Player> firstRead = leaderboard.getLeaderboard();
        leaderboard.updateLeaderboard(player("B", 6));
        ArrayList<Player> secondRead = leaderboard.getLeaderboard();

        assertSame("LeaderboardActivity reads the same list the PlayerActivity updates",
                firstRead, secondRead);
        assertEquals(2, secondRead.size());
    }
}
