package ca.western.cs2212.keyventure.account;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for AccountManager using JUnit 5.
 *
 * @author Team 5
 */
public class AccountManagerTest {

    // AI assistance: helped create a simple in-memory test storage that tracks saved players and save calls.
    private static class FakePlayerStorage implements AccountManager.PlayerStorage {
        private final List<Player> initialPlayers;
        private List<Player> lastSavedPlayers = new ArrayList<>();
        private int saveCount = 0;

        FakePlayerStorage(List<Player> initialPlayers) {
            this.initialPlayers = initialPlayers;
        }

        @Override
        public List<Player> loadPlayers() {
            return new ArrayList<>(initialPlayers);
        }

        @Override
        public void savePlayers(List<Player> players) {
            this.lastSavedPlayers = new ArrayList<>(players);
            this.saveCount++;
        }
    }

    private FakePlayerStorage fakeStorage;
    private AccountManager manager;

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
        fakeStorage = new FakePlayerStorage(List.of());
        manager = new AccountManager(fakeStorage);
    }

    @AfterEach
    public void tearDown() {
        System.out.println("tearDown()");
    }

    /**
     * Checks that no player is logged in at the start.
     */
    @Test
    public void testGetCurrentPlayerInitiallyNull() {
        System.out.println("getCurrentPlayerInitiallyNull");
        Player result = manager.getCurrentPlayer();
        assertNull(result);
    }

    // AI assistance: helped set up the valid account creation checks, including username normalization and storage saves.
    /**
     * Checks that creating an account normalizes the username, logs in the player, and saves it.
     */
    @Test
    public void testCreateAccountValid() {
        System.out.println("createAccountValid");
        char[] password = "secretPassword".toCharArray();

        Player created = manager.createAccount("  RandomUser  ", password);

        assertNotNull(created);
        assertEquals("randomuser", created.getUsername());
        assertEquals(created, manager.getCurrentPlayer());
        assertEquals(1, fakeStorage.saveCount);
        assertEquals(1, fakeStorage.lastSavedPlayers.size());
    }

    // AI assistance: helped write the loop that checks every character in the password array was cleared to '\0'.
    /**
     * Checks that creating an account wipes the password characters afterward.
     */
    @Test
    public void testCreateAccountWipesPassword() {
        System.out.println("createAccountWipesPassword");
        char[] password = {'p', 'a', 's', 's', '1'};

        manager.createAccount("playerOne", password);

        for (char c : password) {
            assertEquals('\0', c);
        }
    }

    /**
     * Checks that duplicate usernames are blocked even when casing differs.
     */
    @Test
    public void testCreateAccountDuplicateUsernameThrows() {
        System.out.println("createAccountDuplicateUsernameThrows");
        manager.createAccount("PlayerOne", "pass1234".toCharArray());

        assertThrows(IllegalArgumentException.class, () -> {
            manager.createAccount("playerone", "other5678".toCharArray());
        });
    }

    /**
     * Checks that a blank username throws an exception.
     */
    @Test
    public void testCreateAccountBlankUsernameThrows() {
        System.out.println("createAccountBlankUsernameThrows");
        assertThrows(IllegalArgumentException.class, () -> {
            manager.createAccount("   ", "pass1234".toCharArray());
        });
    }

    /**
     * Checks that a username shorter than 3 characters throws an exception.
     */
    @Test
    public void testCreateAccountShortUsernameThrows() {
        System.out.println("createAccountShortUsernameThrows");
        assertThrows(IllegalArgumentException.class, () -> {
            manager.createAccount("ab", "pass1234".toCharArray());
        });
    }

    /**
     * Checks that a password shorter than 4 characters throws an exception.
     */
    @Test
    public void testCreateAccountShortPasswordThrows() {
        System.out.println("createAccountShortPasswordThrows");
        assertThrows(IllegalArgumentException.class, () -> {
            manager.createAccount("validUser", "123".toCharArray());
        });
    }

    /**
     * Checks that logging in with valid credentials sets the current player.
     */
    @Test
    public void testLoginSuccess() {
        System.out.println("loginSuccess");
        manager.createAccount("Alice", "myPass123".toCharArray());

        Player loggedIn = manager.login("  ALICE ", "myPass123".toCharArray());

        assertNotNull(loggedIn);
        assertEquals("alice", loggedIn.getUsername());
        assertEquals(loggedIn, manager.getCurrentPlayer());
    }

    // AI assistance: helped structure the failed login check and password buffer wipe verification.
    /**
     * Checks that a wrong password returns null and still wipes the password array.
     */
    @Test
    public void testLoginWrongPasswordReturnsNullAndWipesPassword() {
        System.out.println("loginWrongPasswordReturnsNullAndWipesPassword");
        manager.createAccount("Alice", "myPass123".toCharArray());
        char[] wrongAttempt = {'w', 'r', 'o', 'n', 'g'};

        Player result = manager.login("alice", wrongAttempt);

        assertNull(result);
        for (char c : wrongAttempt) {
            assertEquals('\0', c);
        }
    }

    /**
     * Checks that logging in with an unknown username returns null.
     */
    @Test
    public void testLoginUnknownUserReturnsNull() {
        System.out.println("loginUnknownUserReturnsNull");
        Player result = manager.login("nobody", "pass1234".toCharArray());
        assertNull(result);
    }

    // AI assistance: helped write the check verifying that listPlayers returns a read-only list.
    /**
     * Checks that listPlayers returns a read-only list that cannot be modified directly.
     */
    @Test
    public void testListPlayersUnmodifiable() {
        System.out.println("listPlayersUnmodifiable");
        manager.createAccount("user1", "pass1234".toCharArray());
        manager.createAccount("user2", "pass1234".toCharArray());

        List<Player> players = manager.listPlayers();

        assertEquals(2, players.size());
        assertThrows(UnsupportedOperationException.class, () -> {
            players.add(new Player("user3"));
        });
    }

    /**
     * Checks that the no-argument constructor works without a storage object.
     */
    @Test
    public void testDefaultConstructorWorksWithEmptyStorage() {
        System.out.println("testDefaultConstructorWorksWithEmptyStorage");
        AccountManager noStorageManager = new AccountManager();
        Player created = noStorageManager.createAccount("soloUser", "pass1234".toCharArray());

        assertNotNull(created);
        assertTrue(noStorageManager.listPlayers().contains(created));
    }

    // AI assistance: helped write JUnit 5 tests for logout, password reset with re-hashing/wiping, and persistPlayers.
    /**
     * Checks that logout clears the active player while keeping the account stored.
     */
    @Test
    public void testLogoutClearsCurrentPlayer() {
        System.out.println("logoutClearsCurrentPlayer");
        Player created = manager.createAccount("VaishUser", "oldPass123".toCharArray());
        assertEquals(created, manager.getCurrentPlayer());

        manager.logout();

        assertNull(manager.getCurrentPlayer());
        assertEquals(1, manager.listPlayers().size());
    }

    /**
     * Checks that resetPassword updates credentials, saves to storage, wipes the buffer,
     * and allows login with the new password while rejecting the old one.
     */
    @Test
    public void testResetPasswordUpdatesCredentialsAndWipesBuffer() {
        System.out.println("resetPasswordUpdatesCredentialsAndWipesBuffer");
        Player player = manager.createAccount("VaishUser", "oldPass123".toCharArray());
        String oldSalt = player.getPasswordSalt();
        String oldHash = player.getPasswordHash();
        int savesBeforeReset = fakeStorage.saveCount;

        char[] newPassword = {'n', 'e', 'w', 'P', 'a', 's', 's', '9'};
        manager.resetPassword("  VAISHUSER ", newPassword);

        for (char c : newPassword) {
            assertEquals('\0', c);
        }
        assertEquals(savesBeforeReset + 1, fakeStorage.saveCount);
        assertNotEquals(oldSalt, player.getPasswordSalt());
        assertNotEquals(oldHash, player.getPasswordHash());

        assertNull(manager.login("vaishuser", "oldPass123".toCharArray()));
        assertNotNull(manager.login("vaishuser", "newPass9".toCharArray()));
    }

    /**
     * Checks that resetPassword rejects unknown users and short passwords.
     */
    @Test
    public void testResetPasswordInvalidInputsThrow() {
        System.out.println("resetPasswordInvalidInputsThrow");
        manager.createAccount("VaishUser", "oldPass123".toCharArray());

        assertThrows(IllegalArgumentException.class, () -> {
            manager.resetPassword("missingUser", "newPass123".toCharArray());
        });
        assertThrows(IllegalArgumentException.class, () -> {
            manager.resetPassword("VaishUser", "123".toCharArray());
        });
    }

    /**
     * Checks that persistPlayers writes current in-memory players to storage.
     */
    @Test
    public void testPersistPlayersSavesCurrentState() {
        System.out.println("persistPlayersSavesCurrentState");
        Player player = manager.createAccount("VaishUser", "pass1234".toCharArray());
        player.setPoints(500);
        int savesBeforePersist = fakeStorage.saveCount;

        manager.persistPlayers();

        assertEquals(savesBeforePersist + 1, fakeStorage.saveCount);
        assertEquals(1, fakeStorage.lastSavedPlayers.size());
        assertEquals(500, fakeStorage.lastSavedPlayers.get(0).getPoints());
    }
}