package ca.western.cs2212.keyventure.account;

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
        player.setHighestUnlockedLevel(5);
        assertEquals(5, player.getHighestUnlockedLevel());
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
     * Checks that resetStatistics clears progress and skins back to default while keeping credentials.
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
    }

    /**
     * Checks that recordResult throws UnsupportedOperationException until implemented.
     */
    @Test
    public void testRecordResultNotImplementedThrows() {
        System.out.println("recordResultNotImplementedThrows");
        assertThrows(UnsupportedOperationException.class, () -> {
            player.recordResult(null);
        });
    }
}