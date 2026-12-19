package ca.western.cs2212.keyventure.account;

import ca.western.cs2212.keyventure.game.GameResult;
import ca.western.cs2212.keyventure.data.JsonDataStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests badge earning, duplicate prevention and persistence.
 *
 * @author Vidhi Kothawala
 * AI assistance: ChatGPT
 */
class BadgeBackendTest {

    @TempDir
    Path tempDirectory;

    private GameResult result(double wpm, double accuracy,
                              boolean completed) {
        return new GameResult(
                1, 100, completed, wpm, accuracy,
                0, wpm, 20, 60.0, 20, 100, 100
        );
    }

    @Test
    void newPlayerHasNoBadges() {
        Player player = new Player("testPlayer");

        assertTrue(player.getEarnedBadges().isEmpty());
    }

    @Test
    void earnsSteadyTypistAtThreshold() {
        Player player = new Player("testPlayer");

        player.recordResult(result(20, 90, true));

        assertTrue(player.hasBadge(Player.STEADY_TYPIST));
        assertFalse(player.hasBadge(Player.SPEED_AND_PRECISION));
    }

    @Test
    void earnsBothBadgesAtHigherThreshold() {
        Player player = new Player("testPlayer");

        player.recordResult(result(40, 95, true));

        assertTrue(player.hasBadge(Player.STEADY_TYPIST));
        assertTrue(player.hasBadge(Player.SPEED_AND_PRECISION));
    }

    @Test
    void belowThresholdDoesNotEarnBadge() {
        Player player = new Player("testPlayer");

        player.recordResult(result(19, 100, true));
        player.recordResult(result(50, 89, true));

        assertTrue(player.getEarnedBadges().isEmpty());
    }

    @Test
    void incompleteLevelDoesNotEarnBadges() {
        Player player = new Player("testPlayer");

        player.recordResult(result(60, 100, false));

        assertTrue(player.getEarnedBadges().isEmpty());
    }

    @Test
    void badgesAreNotDuplicated() {
        Player player = new Player("testPlayer");

        player.recordResult(result(40, 95, true));
        player.recordResult(result(50, 100, true));

        assertEquals(2, player.getEarnedBadges().size());
    }

    @Test
    void badgesPersistAfterSavingAndLoading()
            throws IOException {

        Player player = new Player("testPlayer");
        player.recordResult(result(40, 95, true));

        JsonDataStore store = new JsonDataStore(tempDirectory);

        store.savePlayers(List.of(player));

        Player loaded = store.loadPlayers().get(0);

        assertEquals(player.getEarnedBadges(),
                     loaded.getEarnedBadges());
    }

    @Test
    void typingStatisticsResetPreservesBadges() {
        Player player = new Player("testPlayer");

        player.recordResult(result(40, 95, true));
        player.resetTypingStatistics();

        assertEquals(2, player.getEarnedBadges().size());
    }
}
