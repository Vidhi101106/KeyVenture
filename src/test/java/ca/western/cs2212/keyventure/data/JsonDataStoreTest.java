package ca.western.cs2212.keyventure.data;

import ca.western.cs2212.keyventure.account.Player;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for JsonDataStore using JUnit 5.
 *
 * @author Team 5
 */
public class JsonDataStoreTest {

    // Temporary folder managed by JUnit 5 and cleaned up automatically after tests
    @TempDir
    Path tempDir;

    private Path storeDir;
    private JsonDataStore store;

    @BeforeAll
    public static void setUpClass() {
        System.out.println("setUpClass()");
    }

    @AfterAll
    public static void tearDownClass() {
        System.out.println("tearDownClass()");
    }

    // AI assistance: helped set up a clean test subfolder and JsonDataStore instance before each test.
    @BeforeEach
    public void setUp() {
        System.out.println("setUp()");
        storeDir = tempDir.resolve("data");
        store = new JsonDataStore(storeDir);
    }

    @AfterEach
    public void tearDown() {
        System.out.println("tearDown()");
    }

    /**
     * Checks that getDirectory returns the folder passed into the constructor.
     */
    @Test
    public void testGetDirectory() {
        System.out.println("getDirectory");
        assertEquals(storeDir, store.getDirectory());
    }

    /**
     * Checks that passing a null folder to the constructor throws an exception.
     */
    @Test
    public void testConstructorNullDirectoryThrows() {
        System.out.println("constructorNullDirectoryThrows");
        assertThrows(NullPointerException.class, () -> {
            new JsonDataStore(null);
        });
    }

    /**
     * Checks that loadPlayers returns an empty list when no save file exists yet.
     */
    @Test
    public void testLoadPlayersMissingFileReturnsEmptyList() throws IOException {
        System.out.println("loadPlayersMissingFileReturnsEmptyList");
        List<Player> players = store.loadPlayers();

        assertNotNull(players);
        assertTrue(players.isEmpty());
    }

    // AI assistance: helped create a blank playerProfile.json file in the test folder to check empty-file handling.
    /**
     * Checks that loadPlayers returns an empty list when playerProfile.json is blank.
     */
    @Test
    public void testLoadPlayersEmptyFileReturnsEmptyList() throws IOException {
        System.out.println("loadPlayersEmptyFileReturnsEmptyList");
        Files.createDirectories(storeDir);
        Path profileFile = storeDir.resolve("playerProfile.json");
        Files.writeString(profileFile, "");

        List<Player> players = store.loadPlayers();

        assertNotNull(players);
        assertTrue(players.isEmpty());
    }

    // AI assistance: helped set up multiple Player profiles with stats and skins to verify saving and reloading.
    /**
     * Checks that saving and loading players preserves their profile fields and creates missing folders.
     */
    @Test
    public void testSaveAndLoadPlayersRoundTrip() throws IOException {
        System.out.println("saveAndLoadPlayersRoundTrip");
        Player p1 = new Player("alice", "salt1", "hash1");
        p1.setHighestUnlockedLevel(3);
        p1.setHighScore(450);
        p1.setEquippedSkin("neon");

        Player p2 = new Player("bob", "salt2", "hash2");
        p2.setBestWpm(65.5);

        store.savePlayers(List.of(p1, p2));
        List<Player> loaded = store.loadPlayers();

        assertEquals(2, loaded.size());
        assertEquals("alice", loaded.get(0).getUsername());
        assertEquals(3, loaded.get(0).getHighestUnlockedLevel());
        assertEquals(450, loaded.get(0).getHighScore());
        assertEquals("neon", loaded.get(0).getEquippedSkin());
        assertEquals("bob", loaded.get(1).getUsername());
        assertEquals(65.5, loaded.get(1).getBestWpm(), 0.001);
    }

    // AI assistance: helped write broken JSON content into playerProfile.json to verify IOException is thrown.
    /**
     * Checks that loadPlayers throws an IOException when the JSON file is invalid.
     */
    @Test
    public void testLoadPlayersMalformedJsonThrowsIOException() throws IOException {
        System.out.println("loadPlayersMalformedJsonThrowsIOException");
        Files.createDirectories(storeDir);
        Path profileFile = storeDir.resolve("playerProfile.json");
        Files.writeString(profileFile, "{ not valid json ");

        assertThrows(IOException.class, () -> {
            store.loadPlayers();
        });
    }

    /**
     * Checks that loadSupervisorCredentials returns null when supervisor.json does not exist yet.
     */
    @Test
    public void testLoadSupervisorCredentialsMissingFileReturnsNull() throws IOException {
        System.out.println("loadSupervisorCredentialsMissingFileReturnsNull");
        assertNull(store.loadSupervisorCredentials());
    }

    // AI assistance: helped create a blank supervisor.json file to verify empty-file handling.
    /**
     * Checks that loadSupervisorCredentials returns null when supervisor.json is blank.
     */
    @Test
    public void testLoadSupervisorCredentialsEmptyFileReturnsNull() throws IOException {
        System.out.println("loadSupervisorCredentialsEmptyFileReturnsNull");
        Files.createDirectories(storeDir);
        Path supervisorFile = storeDir.resolve("supervisor.json");
        Files.writeString(supervisorFile, "");

        assertNull(store.loadSupervisorCredentials());
    }

    // AI assistance: helped verify round-trip saving and reloading of supervisor salt and password hash.
    /**
     * Checks that saving and loading supervisor credentials preserves salt and hash values.
     */
    @Test
    public void testSaveAndLoadSupervisorCredentialsRoundTrip() throws IOException {
        System.out.println("saveAndLoadSupervisorCredentialsRoundTrip");
        store.saveSupervisorCredentials("supSalt123", "supHash456");

        JsonDataStore.SupervisorCredentials loaded = store.loadSupervisorCredentials();

        assertNotNull(loaded);
        assertEquals("supSalt123", loaded.passwordSalt());
        assertEquals("supHash456", loaded.passwordHash());
    }

    // AI assistance: helped write broken JSON into supervisor.json to verify IOException is thrown.
    /**
     * Checks that loadSupervisorCredentials throws an IOException when supervisor.json is invalid.
     */
    @Test
    public void testLoadSupervisorCredentialsMalformedJsonThrowsIOException() throws IOException {
        System.out.println("loadSupervisorCredentialsMalformedJsonThrowsIOException");
        Files.createDirectories(storeDir);
        Path supervisorFile = storeDir.resolve("supervisor.json");
        Files.writeString(supervisorFile, "{ broken json ");

        assertThrows(IOException.class, () -> {
            store.loadSupervisorCredentials();
        });
    }

    /**
     * Checks that saveSupervisorCredentials throws an exception if salt or hash is null.
     */
    @Test
    public void testSaveSupervisorCredentialsNullArgumentsThrow() {
        System.out.println("saveSupervisorCredentialsNullArgumentsThrow");
        assertThrows(NullPointerException.class, () -> {
            store.saveSupervisorCredentials(null, "hash");
        });
        assertThrows(NullPointerException.class, () -> {
            store.saveSupervisorCredentials("salt", null);
        });
    }

    /**
     * Checks that savePlayers throws an exception if given a null list.
     */
    @Test
    public void testSavePlayersNullListThrows() {
        System.out.println("savePlayersNullListThrows");
        assertThrows(NullPointerException.class, () -> {
            store.savePlayers(null);
        });
    }
}