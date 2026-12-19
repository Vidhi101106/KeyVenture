package ca.western.cs2212.keyventure.account;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Supervisor using JUnit 5.
 *
 * @author Team 5
 */
public class SupervisorTest {

    // AI assistance: helped add a storage spy to verify supervisor actions persist changes to storage.
    private static class RecordingStorage implements AccountManager.PlayerStorage {
        private final List<Player> players = new ArrayList<>();
        private int saveCount = 0;

        @Override
        public List<Player> loadPlayers() {
            return new ArrayList<>(players);
        }

        @Override
        public void savePlayers(List<Player> updatedPlayers) {
            players.clear();
            players.addAll(updatedPlayers);
            saveCount++;
        }
    }

    private RecordingStorage recordingStorage;
    private AccountManager accountManager;
    private AtomicInteger highScoreResetCount;
    private Supervisor supervisor;

    @BeforeAll
    public static void setUpClass() {
        System.out.println("setUpClass()");
    }

    @AfterAll
    public static void tearDownClass() {
        System.out.println("tearDownClass()");
    }

    // AI assistance: helped set up an AccountManager, sample student account, counter, and Supervisor before each test.
    @BeforeEach
    public void setUp() {
        System.out.println("setUp()");
        recordingStorage = new RecordingStorage();
        accountManager = new AccountManager(recordingStorage);
        accountManager.createAccount("StudentOne", "studPass1".toCharArray());
        highScoreResetCount = new AtomicInteger(0);
        supervisor = new Supervisor(accountManager, highScoreResetCount::incrementAndGet);
    }

    @AfterEach
    public void tearDown() {
        System.out.println("tearDown()");
    }

    /**
     * Checks that a new Supervisor starts logged out.
     */
    @Test
    public void testDefaultConstructorNotAuthenticated() {
        System.out.println("defaultConstructorNotAuthenticated");
        Supervisor defaultSupervisor = new Supervisor();
        assertFalse(defaultSupervisor.isAuthenticated());
    }

    // AI assistance: helped write checks for the returned salt/hash array and verifying every password character becomes '\0'.
    /**
     * Checks that createSaltedHash makes a salt and hash and clears the password array.
     */
    @Test
    public void testCreateSaltedHashAndWipe() {
        System.out.println("createSaltedHashAndWipe");
        char[] password = {'s', 'u', 'p', 'e', 'r', '1', '2', '3'};

        String[] creds = Supervisor.createSaltedHash(password);

        assertNotNull(creds);
        assertEquals(2, creds.length);
        assertNotNull(creds[0]);
        assertNotNull(creds[1]);
        for (char c : password) {
            assertEquals('\0', c);
        }
    }

    /**
     * Checks that createSaltedHash rejects an empty password.
     */
    @Test
    public void testCreateSaltedHashEmptyThrows() {
        System.out.println("createSaltedHashEmptyThrows");
        assertThrows(IllegalArgumentException.class, () -> {
            Supervisor.createSaltedHash(new char[0]);
        });
    }

    // AI assistance: helped write the login check and loop that confirms the password buffer is wiped after authenticating.
    /**
     * Checks that login works with the right password and wipes the password array.
     */
    @Test
    public void testAuthenticateSuccessAndWipe() {
        System.out.println("authenticateSuccessAndWipe");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        char[] attempt = "teacherPass".toCharArray();

        boolean ok = supervisor.authenticate(attempt);

        assertTrue(ok);
        assertTrue(supervisor.isAuthenticated());
        for (char c : attempt) {
            assertEquals('\0', c);
        }
    }

    /**
     * Checks that login fails with a wrong password and stays logged out.
     */
    @Test
    public void testAuthenticateWrongPasswordFails() {
        System.out.println("authenticateWrongPasswordFails");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);

        boolean ok = supervisor.authenticate("wrongPass".toCharArray());

        assertFalse(ok);
        assertFalse(supervisor.isAuthenticated());
    }

    // AI assistance: helped structure the multi-step flow of logging in first and then updating credentials to verify logout.
    /**
     * Checks that changing credentials logs out an active supervisor session.
     */
    @Test
    public void testConfigureCredentialHashResetsAuthState() {
        System.out.println("configureCredentialHashResetsAuthState");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());
        assertTrue(supervisor.isAuthenticated());

        String[] newCreds = Supervisor.createSaltedHash("newPass".toCharArray());
        supervisor.configureCredentialHash(newCreds[0], newCreds[1]);

        assertFalse(supervisor.isAuthenticated());
    }

    /**
     * Checks that logout signs the supervisor out.
     */
    @Test
    public void testLogout() {
        System.out.println("logout");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());

        supervisor.logout();

        assertFalse(supervisor.isAuthenticated());
    }

    // AI assistance: helped write tests for supervisor password reset authorization, persistence, and input validation.
    /**
     * Checks that resetting a player's password requires supervisor authentication.
     */
    @Test
    public void testResetPlayerPasswordRequiresAuth() {
        System.out.println("resetPlayerPasswordRequiresAuth");
        assertThrows(SecurityException.class, () -> {
            supervisor.resetPlayerPassword("studentone", "newPass123".toCharArray());
        });
    }

    /**
     * Checks that an authenticated supervisor can reset and persist a player's password.
     */
    @Test
    public void testResetPlayerPasswordSuccessAndPersists() {
        System.out.println("resetPlayerPasswordSuccessAndPersists");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());
        int savesBeforeReset = recordingStorage.saveCount;

        supervisor.resetPlayerPassword("STUDENTONE", "newStudPass2".toCharArray());

        assertEquals(savesBeforeReset + 1, recordingStorage.saveCount);
        assertNull(accountManager.login("studentone", "studPass1".toCharArray()));
        assertNotNull(accountManager.login("studentone", "newStudPass2".toCharArray()));
    }

    /**
     * Checks that resetting a player's password rejects blank usernames and short passwords.
     */
    @Test
    public void testResetPlayerPasswordInvalidInputsThrow() {
        System.out.println("resetPlayerPasswordInvalidInputsThrow");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());

        assertThrows(IllegalArgumentException.class, () -> {
            supervisor.resetPlayerPassword("   ", "newPass123".toCharArray());
        });
        assertThrows(IllegalArgumentException.class, () -> {
            supervisor.resetPlayerPassword("studentone", "123".toCharArray());
        });
    }

    /**
     * Checks that resetting high scores is blocked when not logged in.
     */
    @Test
    public void testResetHighScoresRequiresAuth() {
        System.out.println("resetHighScoresRequiresAuth");
        assertThrows(SecurityException.class, () -> {
            supervisor.resetHighScores();
        });
        assertEquals(0, highScoreResetCount.get());
    }

    // AI assistance: helped verify typing-only reset requires supervisor authentication.
    /**
     * Checks that resetting only typing statistics is blocked when not logged in.
     */
    @Test
    public void testResetPlayerTypingStatisticsRequiresAuth() {
        System.out.println("resetPlayerTypingStatisticsRequiresAuth");
        assertThrows(SecurityException.class, () -> {
            supervisor.resetPlayerTypingStatistics(
                    "studentone",
                    accountManager,
                    () -> recordingStorage.savePlayers(accountManager.listPlayers()));
        });
    }

    // AI assistance: helped verify typing-only reset clears typing metrics while keeping level, points, high score, and skins.
    /**
     * Checks that resetting only typing statistics clears typing metrics and history
     * while preserving level, points, high score, skins, and persisting changes.
     */
    @Test
    public void testResetPlayerTypingStatisticsSuccessAndPersists() {
        System.out.println("resetPlayerTypingStatisticsSuccessAndPersists");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());

        Player target = accountManager.login("studentone", "studPass1".toCharArray());
        target.setHighestUnlockedLevel(3);
        target.setHighScore(650);
        target.setPoints(200);
        target.setEquippedSkin("neon");
        target.setBestWpm(72.0);
        target.setBestAccuracy(96.0);
        target.setTotalSessions(4);
        target.setTotalCorrectWords(120);
        int savesBeforeReset = recordingStorage.saveCount;

        supervisor.resetPlayerTypingStatistics(
                "  STUDENTONE  ",
                accountManager,
                () -> recordingStorage.savePlayers(accountManager.listPlayers()));

        assertEquals(0, target.getTotalSessions());
        assertEquals(0, target.getTotalCorrectWords());
        assertEquals(0.0, target.getBestWpm(), 0.001);
        assertEquals(0.0, target.getBestAccuracy(), 0.001);
        assertTrue(target.getSessionHistory().isEmpty());

        assertEquals(3, target.getHighestUnlockedLevel());
        assertEquals(650, target.getHighScore());
        assertEquals(200, target.getPoints());
        assertEquals("neon", target.getEquippedSkin());
        assertEquals(savesBeforeReset + 1, recordingStorage.saveCount);
    }

    /**
     * Checks that resetting typing statistics for a missing player throws an exception.
     */
    @Test
    public void testResetPlayerTypingStatisticsUnknownPlayerThrows() {
        System.out.println("resetPlayerTypingStatisticsUnknownPlayerThrows");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());

        assertThrows(IllegalArgumentException.class, () -> {
            supervisor.resetPlayerTypingStatistics(
                    "missingUser",
                    accountManager,
                    () -> recordingStorage.savePlayers(accountManager.listPlayers()));
        });
    }

    /**
     * Checks that resetting high scores runs the reset action when logged in.
     */
    @Test
    public void testResetHighScoresRunsActionWhenAuthenticated() {
        System.out.println("resetHighScoresRunsActionWhenAuthenticated");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());

        supervisor.resetHighScores();

        assertEquals(1, highScoreResetCount.get());
    }
}