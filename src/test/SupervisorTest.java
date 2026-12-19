package ca.western.cs2212.keyventure.account;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
        accountManager = new AccountManager();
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

    /**
     * Checks that resetting player stats is blocked when not logged in.
     */
    @Test
    public void testResetPlayerStatisticsRequiresAuth() {
        System.out.println("resetPlayerStatisticsRequiresAuth");
        assertThrows(SecurityException.class, () -> {
            supervisor.resetPlayerStatistics("studentone");
        });
    }

    // AI assistance: helped set up supervisor login, student login, sample stats, and case-insensitive username reset verification.
    /**
     * Checks that resetting a player's stats works regardless of uppercase or spaces in the name.
     */
    @Test
    public void testResetPlayerStatisticsSuccess() {
        System.out.println("resetPlayerStatisticsSuccess");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());

        Player target = accountManager.login("studentone", "studPass1".toCharArray());
        target.setHighScore(500);
        target.setPoints(120);

        supervisor.resetPlayerStatistics("  STUDENTONE  ");

        assertEquals(0, target.getHighScore());
        assertEquals(0, target.getPoints());
        assertEquals(1, target.getHighestUnlockedLevel());
    }

    // AI assistance: helped set up authentication before testing the missing-player exception case.
    /**
     * Checks that resetting stats for a username that does not exist throws an exception.
     */
    @Test
    public void testResetPlayerStatisticsUnknownPlayerThrows() {
        System.out.println("resetPlayerStatisticsUnknownPlayerThrows");
        String[] creds = Supervisor.createSaltedHash("teacherPass".toCharArray());
        supervisor.configureCredentialHash(creds[0], creds[1]);
        supervisor.authenticate("teacherPass".toCharArray());

        assertThrows(IllegalArgumentException.class, () -> {
            supervisor.resetPlayerStatistics("missingUser");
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