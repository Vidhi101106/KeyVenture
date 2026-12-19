package ca.western.cs2212.keyventure.account;

import ca.western.cs2212.keyventure.data.JsonDataStore;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Handles parent or teacher login and protects sensitive actions like resetting accounts or high scores.
 *
 * @author Team 5
 */
public class Supervisor {

    // Settings for turning a password into a secure key using PBKDF2-HMAC-SHA256
    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;

    // Dependencies needed before running protected actions
    private final AccountManager accountManager;
    private final Runnable highScoreResetAction;

    // Saved login data and whether someone is currently logged in
    private String expectedSaltBase64;
    private String expectedHashBase64;
    private boolean authenticated;

    /**
     * Creates a supervisor with no account manager and an empty high-score reset action.
     */
    public Supervisor() {
        this(null, () -> { });
    }

    /**
     * Creates a supervisor with an account manager and a callback for resetting high scores.
     *
     * @param accountManager manages player accounts, or null if not needed
     * @param highScoreResetAction runs when high scores are reset
     */
    public Supervisor(AccountManager accountManager, Runnable highScoreResetAction) {
        this.accountManager = accountManager;
        this.highScoreResetAction = highScoreResetAction != null ? highScoreResetAction : () -> { };
    }

    /**
     * Loads the saved salt and password hash, and logs out any current session.
     *
     * @param saltBase64 saved salt string
     * @param hashBase64 saved password hash string
     */
    public void configureCredentialHash(String saltBase64, String hashBase64) {
        this.expectedSaltBase64 = Objects.requireNonNull(saltBase64, "saltBase64 must not be null");
        this.expectedHashBase64 = Objects.requireNonNull(hashBase64, "hashBase64 must not be null");
        this.authenticated = false; // Force a fresh login after changing credentials
    }

    // AI assistance: helped generate the random salt, derive the hash, format the output pair, and wipe the password array.
    /**
     * Creates a new random salt and password hash, then wipes the password from memory.
     *
     * @param password password characters to hash and clear
     * @return array with the salt first and the password hash second
     */
    public static String[] createSaltedHash(char[] password) {
        if (password == null || password.length == 0) {
            wipe(password); // Clear password before rejecting empty input
            throw new IllegalArgumentException("Supervisor password must not be empty");
        }
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        try {
            byte[] hash = deriveHash(password, salt);
            return new String[] {
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash)
            };
        } finally {
            wipe(password); // Always clear the password from memory when finished
        }
    }

    // AI assistance: helped set up decoding stored credentials, safe hash comparison, login state updates, and password cleanup.
    /**
     * Checks a password against the saved salt and hash, updates login state, and wipes the password.
     *
     * @param password password characters to check and clear
     * @return true if the password matches, false otherwise
     */
    public boolean authenticate(char[] password) {
        if (password == null || password.length == 0 || expectedSaltBase64 == null || expectedHashBase64 == null) {
            wipe(password); // Clear password before returning false
            this.authenticated = false;
            return false;
        }

        try {
            byte[] salt = Base64.getDecoder().decode(expectedSaltBase64);
            byte[] expected = Base64.getDecoder().decode(expectedHashBase64);
            byte[] actual = deriveHash(password, salt);
            boolean matches = MessageDigest.isEqual(expected, actual);
            this.authenticated = matches;
            return matches;
        } catch (IllegalArgumentException e) {
            this.authenticated = false;
            return false;
        } finally {
            wipe(password); // Always clear the password from memory after checking
        }
    }

    /**
     * Checks whether a supervisor is currently logged in.
     *
     * @return true if logged in, false otherwise
     */
    public boolean isAuthenticated() {
        return authenticated;
    }

    /**
     * Logs out the current supervisor session.
     */
    public void logout() {
        this.authenticated = false;
    }

    /** Returns true if supervisor salt and password hash are configured. */
    public boolean isConfigured() {
        return expectedSaltBase64 != null && !expectedSaltBase64.isBlank()
                && expectedHashBase64 != null && !expectedHashBase64.isBlank();
    }

    // AI assistance: helped connect Supervisor credential setup and loading with JsonDataStore.
    /**
     * Configures a new supervisor password, hashes it with a fresh salt, and saves it to storage.
     *
     * @param rawPassword new supervisor password characters (wiped after hashing)
     * @param dataStore   persistence store for supervisor credentials
     * @throws IOException if saving credentials fails
     */
    public void configureAndSavePassword(char[] rawPassword, JsonDataStore dataStore) throws IOException {
        Objects.requireNonNull(dataStore, "dataStore must not be null");
        String[] saltAndHash = createSaltedHash(rawPassword);
        configureCredentialHash(saltAndHash[0], saltAndHash[1]);
        dataStore.saveSupervisorCredentials(saltAndHash[0], saltAndHash[1]);
    }

    /**
     * Loads previously saved supervisor credentials from storage if present.
     *
     * @param dataStore persistence store for supervisor credentials
     * @return true if credentials were found and loaded, false otherwise
     * @throws IOException if reading credentials fails
     */
    public boolean loadCredentials(JsonDataStore dataStore) throws IOException {
        Objects.requireNonNull(dataStore, "dataStore must not be null");
        JsonDataStore.SupervisorCredentials creds = dataStore.loadSupervisorCredentials();
        if (creds == null || creds.passwordSalt() == null || creds.passwordHash() == null) {
            return false;
        }
        configureCredentialHash(creds.passwordSalt(), creds.passwordHash());
        return true;
    }

    // AI assistance: helped add supervisor-authorized password reset and persist stat/password changes via AccountManager.
    /**
     * Resets only typing statistics for a player when authenticated, preserving
     * unlocked level, points, high score, and skins, then persists changes.
     */
    public void resetPlayerTypingStatistics(String username, AccountManager accountManager, Runnable persistAction) {
        if (!authenticated) {
            throw new SecurityException("Supervisor must be authenticated.");
        }
        if (accountManager == null) {
            throw new IllegalStateException("AccountManager is required.");
        }
        String normalized = username == null ? "" : username.trim().toLowerCase();
        Player target = accountManager.listPlayers().stream()
                .filter(p -> p.getUsername() != null && p.getUsername().trim().toLowerCase().equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + username));

        target.resetTypingStatistics();
        if (persistAction != null) {
            persistAction.run();
        }
    }

    /**
     * Resets a player's password and persists the updated credentials after verifying supervisor login.
     *
     * @param username username of the player whose password should be reset
     * @param newPassword new password characters to set and wipe from memory
     */
    public void resetPlayerPassword(String username, char[] newPassword) {
        requireAuthenticated();
        if (username == null || username.isBlank()) {
            wipe(newPassword);
            throw new IllegalArgumentException("Target username must not be blank");
        }
        if (accountManager == null) {
            wipe(newPassword);
            throw new IllegalStateException("AccountManager is not configured");
        }

        accountManager.resetPassword(username, newPassword);
    }


    /**
     * Resets high scores if a supervisor is logged in.
     */
    public void resetHighScores() {
        requireAuthenticated();
        highScoreResetAction.run();
    }

    /**
     * Blocks the action with a SecurityException if no supervisor is logged in.
     */
    private void requireAuthenticated() {
        if (!authenticated) {
            throw new SecurityException("Supervisor authorization required");
        }
    }

    // AI assistance: helped set up PBKDF2 key derivation and clear sensitive password data in a finally block.
    /**
     * Hashes a password with a salt using PBKDF2 and clears internal password data afterward.
     *
     * @param password password characters used to compute the hash
     * @param salt random salt bytes mixed into the hash
     * @return derived hash bytes
     */
    private static byte[] deriveHash(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to verify supervisor credentials", e);
        } finally {
            spec.clearPassword(); // Clear internal password data from memory
        }
    }

    /**
     * Overwrites every character in the password array with null characters.
     *
     * @param password password array to wipe
     */
    private static void wipe(char[] password) {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}