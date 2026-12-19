package ca.western.cs2212.keyventure.account;

import ca.western.cs2212.keyventure.game.GameResult;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Player using JUnit 5.
 *
 * @author Team 5
 */
public class PlayerTest {

    private Player player;

    @BeforeAll
    public static void setUpClass() {
        System.out.println("setUpClass()");
    }

    @AfterAll
    public static void tearDownClass() {
        System.out.println("tearDownClass()");
    }

    @BeforeEach
    public void setUp() {
        System.out.println("setUp()");
        player = new Player("VaishUser");
    }

    @AfterEach
    public void tearDown() {
        System.out.println("tearDown()");
    }

    /**
     * Checks that the no-argument constructor starts with level 1 and the "default" skin.
     */
    @Test
    public void testDefaultConstructor() {
        System.out.println("defaultConstructor");
        Player defaultPlayer = new Player();

        assertEquals(1, defaultPlayer.getHighestUnlockedLevel());
        assertEquals("default", defaultPlayer.getEquippedSkin());
        assertEquals(List.of("default"), defaultPlayer.getUnlockedSkins());
        assertTrue(defaultPlayer.getSessionHistory().isEmpty());
    }

    /**
     * Checks that passing a username trims extra spaces and sets default values.
     */
    @Test
    public void testUsernameConstructor() {
        System.out.println("usernameConstructor");
        Player trimmedPlayer = new Player("  TestPlayer  ");

        assertEquals("TestPlayer", trimmedPlayer.getUsername());
        assertEquals(1, trimmedPlayer.getHighestUnlockedLevel());
        assertEquals(List.of("default"), trimmedPlayer.getUnlockedSkins());
    }

    /**
     * Checks that the credential constructor stores username, salt, and password hash.
     */
    @Test
    public void testCredentialConstructor() {
        System.out.println("credentialConstructor");
        Player credPlayer = new Player("secureUser", "salt123", "hash456");

        assertEquals("secureUser", credPlayer.getUsername());
        assertEquals("salt123", credPlayer.getPasswordSalt());
        assertEquals("hash456", credPlayer.getPasswordHash());
        assertNotNull(credPlayer.getUnlockedSkins());
        assertTrue(credPlayer.getUnlockedSkins().contains("default"));
    }

    /**
     * Checks that setHighestUnlockedLevel updates to a valid level above 1.
     */
    @Test
    public void testSetHighestUnlockedLevelValid() {
        System.out.println("setHighestUnlockedLevelValid");
        player.setHighestUnlockedLevel(3);
        assertEquals(3, player.getHighestUnlockedLevel());
    }

    /**
     * Checks that setHighestUnlockedLevel never drops below level 1.
     */
    @Test
    public void testSetHighestUnlockedLevelMinimumOne() {
        System.out.println("setHighestUnlockedLevelMinimumOne");
        player.setHighestUnlockedLevel(-3);
        assertEquals(1, player.getHighestUnlockedLevel());
    }

    /**
     * Checks that setHighScore updates with a valid positive score.
     */
    @Test
    public void testSetHighScoreValid() {
        System.out.println("setHighScoreValid");
        player.setHighScore(1500);
        assertEquals(1500, player.getHighScore());
    }

    /**
     * Checks that setHighScore is kept to at least 0 for negative values.
     */
    @Test
    public void testSetHighScoreMinimumZero() {
        System.out.println("setHighScoreMinimumZero");
        player.setHighScore(-50);
        assertEquals(0, player.getHighScore());
    }

    /**
     * Checks that setPoints is kept to at least 0 for negative values.
     */
    @Test
    public void testSetPointsMinimumZero() {
        System.out.println("setPointsMinimumZero");
        player.setPoints(-10);
        assertEquals(0, player.getPoints());
    }

    /**
     * Checks that setTotalSessions is kept to at least 0 for negative values.
     */
    @Test
    public void testSetTotalSessionsMinimumZero() {
        System.out.println("setTotalSessionsMinimumZero");
        player.setTotalSessions(-2);
        assertEquals(0, player.getTotalSessions());
    }

    /**
     * Checks that setTotalCorrectWords is kept to at least 0 for negative values.
     */
    @Test
    public void testSetTotalCorrectWordsMinimumZero() {
        System.out.println("setTotalCorrectWordsMinimumZero");
        player.setTotalCorrectWords(-15);
        assertEquals(0, player.getTotalCorrectWords());
    }

    /**
     * Checks that setBestWpm updates with a valid WPM value.
     */
    @Test
    public void testSetBestWpmValid() {
        System.out.println("setBestWpmValid");
        player.setBestWpm(78.5);
        assertEquals(78.5, player.getBestWpm(), 0.001);
    }

    /**
     * Checks that setBestWpm is kept to at least 0.0 for negative values.
     */
    @Test
    public void testSetBestWpmMinimumZero() {
        System.out.println("setBestWpmMinimumZero");
        player.setBestWpm(-12.0);
        assertEquals(0.0, player.getBestWpm(), 0.001);
    }

    /**
     * Checks that setBestAccuracy updates with a valid accuracy value.
     */
    @Test
    public void testSetBestAccuracyValid() {
        System.out.println("setBestAccuracyValid");
        player.setBestAccuracy(96.4);
        assertEquals(96.4, player.getBestAccuracy(), 0.001);
    }

    /**
     * Checks that setBestAccuracy is kept to at least 0.0 for negative values.
     */
    @Test
    public void testSetBestAccuracyMinimumZero() {
        System.out.println("setBestAccuracyMinimumZero");
        player.setBestAccuracy(-5.5);
        assertEquals(0.0, player.getBestAccuracy(), 0.001);
    }

    // AI assistance: helped write the test checking that equipping a skin adds it once without duplicates.
    /**
     * Checks that equipping a skin sets it active and unlocks it once.
     */
    @Test
    public void testSetEquippedSkinAddsAndEquips() {
        System.out.println("setEquippedSkinAddsAndEquips");
        player.setEquippedSkin("neon");
        player.setEquippedSkin("neon");

        assertEquals("neon", player.getEquippedSkin());
        assertEquals(List.of("default", "neon"), player.getUnlockedSkins());
    }

    /**
     * Checks that blank or null skin names are ignored when equipping.
     */
    @Test
    public void testSetEquippedSkinIgnoresBlankOrNull() {
        System.out.println("setEquippedSkinIgnoresBlankOrNull");
        player.setEquippedSkin("   ");
        player.setEquippedSkin(null);

        assertEquals("default", player.getEquippedSkin());
        assertEquals(List.of("default"), player.getUnlockedSkins());
    }

    /**
     * Checks that getUnlockedSkins cannot be modified directly by callers.
     */
    @Test
    public void testGetUnlockedSkinsUnmodifiable() {
        System.out.println("getUnlockedSkinsUnmodifiable");
        List<String> skins = player.getUnlockedSkins();

        assertThrows(UnsupportedOperationException.class, () -> {
            skins.add("cyber");
        });
    }

    // AI assistance: helped write the test verifying "default" stays first while blanks and duplicates are removed.
    /**
     * Checks that setUnlockedSkins keeps "default" first, skips blanks, and removes duplicates.
     */
    @Test
    public void testSetUnlockedSkinsNormalizesList() {
        System.out.println("setUnlockedSkinsNormalizesList");
        player.setUnlockedSkins(List.of("retro", "  ", "retro", "default", "ocean"));

        assertEquals(List.of("default", "retro", "ocean"), player.getUnlockedSkins());
    }

    // AI assistance: helped set up a populated Player profile and verify all stats and skins reset while login fields stay intact.
    /**
     * Checks that resetStatistics clears progress, session history, and skins back to default while keeping credentials.
     */
    @Test
    public void testResetStatisticsPreservesCredentials() {
        System.out.println("resetStatisticsPreservesCredentials");
        Player fullPlayer = new Player("VaishUser", "saltValue", "hashValue");
        fullPlayer.setHighestUnlockedLevel(4);
        fullPlayer.setHighScore(900);
        fullPlayer.setPoints(250);
        fullPlayer.setTotalSessions(10);
        fullPlayer.setTotalCorrectWords(400);
        fullPlayer.setBestWpm(85.0);
        fullPlayer.setBestAccuracy(98.2);
        fullPlayer.setEquippedSkin("galaxy");
        fullPlayer.recordResult(new GameResult(
                1, 200, true, 72.0, 95.0, 2, 80.0, 45, 30.0, 1, 95, 100));

        fullPlayer.resetStatistics();

        assertEquals("VaishUser", fullPlayer.getUsername());
        assertEquals("saltValue", fullPlayer.getPasswordSalt());
        assertEquals("hashValue", fullPlayer.getPasswordHash());
        assertEquals(1, fullPlayer.getHighestUnlockedLevel());
        assertEquals(0, fullPlayer.getHighScore());
        assertEquals(0, fullPlayer.getPoints());
        assertEquals(0, fullPlayer.getTotalSessions());
        assertEquals(0, fullPlayer.getTotalCorrectWords());
        assertEquals(0.0, fullPlayer.getBestWpm(), 0.001);
        assertEquals(0.0, fullPlayer.getBestAccuracy(), 0.001);
        assertEquals("default", fullPlayer.getEquippedSkin());
        assertEquals(List.of("default"), fullPlayer.getUnlockedSkins());
        assertTrue(fullPlayer.getSessionHistory().isEmpty());
    }

    // AI assistance: helped write tests for recordResult stats/unlocks/history and unmodifiable/filtered session history.
    /**
     * Checks that recordResult updates totals, bests, unlocks next level on completion, and appends to sessionHistory.
     */
    @Test
    public void testRecordResultUpdatesStatsAndSessionHistory() {
        System.out.println("recordResultUpdatesStatsAndSessionHistory");
        GameResult firstResult = new GameResult(
                1, 300, true, 65.0, 94.0, 3, 74.0, 40, 35.0, 1, 94, 100);
        GameResult secondResult = new GameResult(
                2, 450, false, 75.5, 97.5, 1, 82.0, 55, 40.0, 1, 117, 120);

        player.recordResult(firstResult);
        player.recordResult(secondResult);

        assertEquals(2, player.getTotalSessions());
        assertEquals(95, player.getTotalCorrectWords());
        assertEquals(750, player.getPoints());
        assertEquals(450, player.getHighScore());
        assertEquals(75.5, player.getBestWpm(), 0.001);
        assertEquals(97.5, player.getBestAccuracy(), 0.001);
        assertEquals(2, player.getHighestUnlockedLevel());
        assertEquals(List.of(firstResult, secondResult), player.getSessionHistory());
    }

    /**
     * Checks that recordResult rejects null results.
     */
    @Test
    public void testRecordResultNullThrows() {
        System.out.println("recordResultNullThrows");
        assertThrows(IllegalArgumentException.class, () -> {
            player.recordResult(null);
        });
    }

    // AI assistance: helped verify that resetTypingStatistics clears typing metrics while keeping levels, points, high score, and skins.
    /**
     * Checks that resetTypingStatistics clears typing stats and session history
     * while preserving unlocked level, points, high score, skins, and credentials.
     */
    @Test
    public void testResetTypingStatisticsPreservesProgressionAndSkins() {
        System.out.println("resetTypingStatisticsPreservesProgressionAndSkins");
        Player typedPlayer = new Player("SamplePlayer", "saltValue", "hashValue");
        typedPlayer.setHighestUnlockedLevel(3);
        typedPlayer.setHighScore(900);
        typedPlayer.setPoints(250);
        typedPlayer.setEquippedSkin("galaxy");
        typedPlayer.recordResult(new GameResult(
                1, 300, true, 75.0, 96.5, 2, 80.0, 50, 30.0, 1, 96, 100));

        typedPlayer.resetTypingStatistics();

        assertEquals(0, typedPlayer.getTotalSessions());
        assertEquals(0, typedPlayer.getTotalCorrectWords());
        assertEquals(0.0, typedPlayer.getBestWpm(), 0.001);
        assertEquals(0.0, typedPlayer.getBestAccuracy(), 0.001);
        assertTrue(typedPlayer.getSessionHistory().isEmpty());

        assertEquals("SamplePlayer", typedPlayer.getUsername());
        assertEquals("saltValue", typedPlayer.getPasswordSalt());
        assertEquals("hashValue", typedPlayer.getPasswordHash());
        assertEquals(3, typedPlayer.getHighestUnlockedLevel());
        assertEquals(900, typedPlayer.getHighScore());
        assertEquals(550, typedPlayer.getPoints());
        assertEquals("galaxy", typedPlayer.getEquippedSkin());
        assertEquals(List.of("default", "galaxy"), typedPlayer.getUnlockedSkins());
    }

    /**
     * Checks that getSessionHistory is unmodifiable and setSessionHistory filters out null entries.
     */
    @Test
    public void testSessionHistoryUnmodifiableAndSetFiltersNulls() {
        System.out.println("sessionHistoryUnmodifiableAndSetFiltersNulls");
        GameResult entry = new GameResult(
                1, 150, true, 55.0, 92.0, 4, 62.0, 30, 30.0, 1, 92, 100);

        assertThrows(UnsupportedOperationException.class, () -> {
            player.getSessionHistory().add(entry);
        });

        player.setSessionHistory(Arrays.asList(null, entry, null));
        assertEquals(List.of(entry), player.getSessionHistory());
    }
}