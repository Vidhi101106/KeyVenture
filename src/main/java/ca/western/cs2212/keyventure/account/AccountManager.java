package ca.western.cs2212.keyventure.account;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Creates, authenticates, and switches among locally stored player profiles.
 *
 * @author Team 5
 */
public class AccountManager {

    //Settings for turning a password or passphrase into a 256-bit cryptographic key using PBKDF2-HMAC-SHA256.
    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;

    // Random generator for security values, cached players in memory, and saved player storage
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, Player> playersByUsername = new LinkedHashMap<>();
    private final PlayerStorage storage;

    private boolean loaded = false;
    private Player currentPlayer;

    /**
     * Interface for loading and saving player profiles without tying the code to a specific storage type.
     */
    public interface PlayerStorage {
        /**
         * Reads saved player profiles from storage.
         *
         * @return list of player profiles
         */
        List<Player> loadPlayers();

        /**
         * Saves player profiles to storage.
         *
         * @param players player profiles to persist
         */
        default void savePlayers(List<Player> players) {
            // Left empty by default so read-only or simple test implementations do not have to override it
        }
    }

    /** Fallback storage used when no backing persistence store is provided. */
    private static final PlayerStorage EMPTY_STORAGE = new PlayerStorage() {
        @Override
        public List<Player> loadPlayers() {
            return List.of();
        }

        @Override
        public void savePlayers(List<Player> players) {
            // Intentionally empty when no backing store is configured
        }
    };

    /**
     * Creates a manager with no backing storage yet.
     */
    public AccountManager() {
        this(List.of(), EMPTY_STORAGE);
    }

    /**
     * Creates a manager backed by a persistence implementation such as JsonDataStore.
     *
     * @param storage backing persistence store for player profiles
     */
    public AccountManager(PlayerStorage storage) {
        this(
            storage != null ? storage.loadPlayers() : List.of(),
            storage != null ? storage : EMPTY_STORAGE
        );
    }

    /**
     * Initializes storage and seeds initial players if already loaded.
     *
     * @param initialPlayers preloaded player records, if any
     * @param storage backing persistence store for player profiles
     */
    private AccountManager(List<Player> initialPlayers, PlayerStorage storage) {
        this.storage = Objects.requireNonNull(storage);
        if (initialPlayers != null && !initialPlayers.isEmpty()) {
            for (Player player : initialPlayers) {
                playersByUsername.put(normalizeUsername(player.getUsername()), player);
            }
            this.loaded = true;
        }
    }

    // AI assistance: helped structure account creation with username/password checks, salt generation, Base64 encoding, storage saving, and wiping the password array in a finally block.
    /**
     * Validates input, generates a random salt and password hash, persists the profile,
     * and sets the new player as active while wiping the raw password buffer.
     *
     * @param username desired account username
     * @param password raw password characters to hash and clear after use
     * @return newly created active player profile
     */
    public Player createAccount(String username, char[] password) {
        ensureLoaded();
        String cleanUsername = validateAndNormalizeUsername(username);
        validatePassword(password);

        if (playersByUsername.containsKey(cleanUsername)) {
            wipe(password); // Clear password before rejecting duplicate username
            throw new IllegalArgumentException("Username already exists: " + cleanUsername);
        }

        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);

        try {
            byte[] hash = hashPassword(password, salt);
            String encodedSalt = Base64.getEncoder().encodeToString(salt);
            String encodedHash = Base64.getEncoder().encodeToString(hash);

            Player newPlayer = new Player(cleanUsername, encodedSalt, encodedHash);
            playersByUsername.put(cleanUsername, newPlayer);
            storage.savePlayers(new ArrayList<>(playersByUsername.values()));
            this.currentPlayer = newPlayer;
            return newPlayer;
        } finally {
            wipe(password); // Always wipe password buffer even if hashing or saving fails
        }
    }

    // AI assistance: helped set up decoding stored salt/hash values, comparing hashes safely with MessageDigest.isEqual, updating currentPlayer, and wiping the password buffer.
    /**
     * Authenticates a player using constant-time hash comparison and updates currentPlayer
     * on success, always clearing the password char array afterward.
     *
     * @param username account username for login
     * @param password raw password characters to verify and clear after use
     * @return authenticated Player if credentials match, or null otherwise
     */
    public Player login(String username, char[] password) {
        ensureLoaded();
        if (username == null || password == null || password.length == 0) {
            wipe(password); // Clear password before returning on missing credentials
            return null;
        }

        try {
            String cleanUsername = normalizeUsername(username);
            Player candidate = playersByUsername.get(cleanUsername);
            if (candidate == null) {
                return null;
            }

            byte[] salt = Base64.getDecoder().decode(candidate.getPasswordSalt());
            byte[] expectedHash = Base64.getDecoder().decode(candidate.getPasswordHash());
            byte[] actualHash = hashPassword(password, salt);

            if (MessageDigest.isEqual(expectedHash, actualHash)) {
                this.currentPlayer = candidate;
                return candidate;
            }
            return null;
        } catch (IllegalArgumentException e) {
            return null;
        } finally {
            wipe(password); // Always wipe password buffer after login attempt
        }
    }

    /**
     * Loads players if needed and returns a read-only copy of all saved player profiles.
     *
     *
     * @return unmodifiable list of stored player profiles
     */
    public List<Player> listPlayers() {
        ensureLoaded();
        return List.copyOf(playersByUsername.values());
    }

    /**
     * Returns the currently active player, or null if none is logged in.
     *
     * @return active player profile, or null if logged out
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
    * Loads saved players into memory on first use so later lookups do not hit storage again.    
    */
    private void ensureLoaded() {
        if (!loaded) {
            playersByUsername.clear();
            for (Player player : storage.loadPlayers()) {
                if (player != null && player.getUsername() != null) {
                    playersByUsername.put(normalizeUsername(player.getUsername()), player);
                }
            }
            loaded = true;
        }
    }

    // AI assistance: helped set up PBKDF2WithHmacSHA256 with PBEKeySpec and SecretKeyFactory, plus clearing the key spec in a finally block.
    /**
     * Derives a salted PBKDF2 key and clears the key specification afterward.
     *
     * @param password raw password characters used to derive the key
     * @param salt random salt bytes mixed into key derivation
     * @return derived key bytes for the password
     */
    private byte[] hashPassword(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to securely hash the password", e);
        } finally {
            spec.clearPassword(); // Clear sensitive key material from memory
        }
    }

    /**
     * Checks username presence and length (3 to 24 characters), returning normalized form.
     *
     * @param username raw username to validate and normalize
     * @return trimmed, lowercase username
     */
    private String validateAndNormalizeUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        String normalized = normalizeUsername(username);
        if (normalized.length() < 3 || normalized.length() > 24) {
            throw new IllegalArgumentException("Username must be between 3 and 24 characters");
        }
        return normalized;
    }

    /**
     * Ensures the password meets the minimum 4-character requirement.
     *
     * @param password raw password characters to check
     */
    private void validatePassword(char[] password) {
        if (password == null || password.length < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters");
        }
    }

    /**
     * Trims whitespace and lowercases a username for consistent lookup.
     *
     * @param username raw username string
     * @return trimmed, lowercase username
     */
    private String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }

    /**
     * Overwrites sensitive password characters in memory.
     *
     * @param password password character array to overwrite with null characters
     */
    private void wipe(char[] password) {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }

    // AI assistance: helped ensure active session changes are persisted before clearing currentPlayer on logout.
    /**
     * Persists current player state if possible and logs out the active player session.
     */
    public void logout() {
        if (this.currentPlayer != null) {
            persistPlayers();
        }
        this.currentPlayer = null;
    }

    /**
     * Resets an existing player's password using a fresh salt and PBKDF2 hash,
     * saves updated profiles to storage, and wipes the password buffer.
     *
     * @param username target player's username
     * @param newPassword new raw password characters to hash and clear after use
     * @throws IllegalArgumentException if username is invalid/not found or password is too short
     */
    public void resetPassword(String username, char[] newPassword) {
        ensureLoaded();
        String cleanUsername = validateAndNormalizeUsername(username);
        validatePassword(newPassword);

        Player target = playersByUsername.get(cleanUsername);
        if (target == null) {
            wipe(newPassword);
            throw new IllegalArgumentException("Player not found: " + cleanUsername);
        }

        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);

        try {
            byte[] hash = hashPassword(newPassword, salt);
            target.setPasswordSalt(Base64.getEncoder().encodeToString(salt));
            target.setPasswordHash(Base64.getEncoder().encodeToString(hash));
            persistPlayers();
        } finally {
            wipe(newPassword);
        }
    }

    /**
     * Persists the current in-memory player profiles to backing storage.
     */
    public void persistPlayers() {
        ensureLoaded();
        storage.savePlayers(new ArrayList<>(playersByUsername.values()));
    }
}