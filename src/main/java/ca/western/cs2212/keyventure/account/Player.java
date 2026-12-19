package ca.western.cs2212.keyventure.account;

import ca.western.cs2212.keyventure.game.GameResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Objects;

/** Local player profile, progression, preferences, and statistics.
 * 
 * 
 * @author Team 5
 * @author Vaishnarvee (account backend)
 * @author Vidhi (class skeleton and badges)
 * AI assistance: ChatGPT helped implement badge storage, accessors and award logic.
 */
public class Player {

    // Account credentials
    private String username;
    private String passwordHash;
    private String passwordSalt;

    // Progression and typing performance metrics
    private int highestUnlockedLevel = 1;
    private int highScore;
    private int points;
    private int totalSessions;
    private int totalCorrectWords;
    private double bestWpm;
    private double bestAccuracy;

    // Cosmetic skin selection and inventory
    private String equippedSkin = "default";
    private List<String> unlockedSkins = new ArrayList<>();

    // Earned achievement badges
    public static final String STEADY_TYPIST = "Steady Typist";
    public static final String SPEED_AND_PRECISION = "Speed and Precision";

    private List<String> earnedBadges = new ArrayList<>();

    private PlayerSettings settings = PlayerSettings.defaults();

    /** Returns the saved sound and accessibility preferences. */
    public PlayerSettings getSettings() {
        return settings;
    }

    /** Restores saved preferences, defaulting for older player profiles. */
    public void setSettings(PlayerSettings settings) {
        this.settings = settings == null ? PlayerSettings.defaults() : settings;
    }

    // Recorded session history for aggregate statistics calculation
    private List<GameResult> sessionHistory = new ArrayList<>();

    /** Maximum playable level available in the game. */
    public static final int MAX_LEVEL = 3;

    /** Creates a default player profile with the "default" skin unlocked */
    public Player() {
        this.unlockedSkins.add("default");
    }

    /** Creates a profile with a trimmed, non-null username and default values.
     * 
     * 
     * @param username unique username of this profile
     */
    public Player(String username) {
        this();
        this.username = Objects.requireNonNull(username, "username must not be null").trim();
    }

    // AI assistance: helped with storing the salt and password hash fields.
    /**
     * Creates a player with salted password hash credentials.
     *
     * @param username unique username of this profile
     * @param passwordSalt random salt mixed into password hashing so identical passwords differ
     * @param passwordHash hashed password value stored instead of a raw password
     */
    public Player(String username, String passwordSalt, String passwordHash) {
        this(username); // Runs username setup and unlocks the default skin first
        this.passwordSalt = passwordSalt; // Stores random salt used for hashing
        this.passwordHash = passwordHash; // Stores scrambled password hash
    }

   /** Returns the player's username.
    * 
    * 
    * @return account display name
    */
    public String getUsername() {
        return username;
    }

    /** Sets the player's username. 
     * 
     * 
     * @param username account display name
    */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Returns hashed password. 
     * 
     * 
     * @return stored password hash
    */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Sets hashed password. 
     * 
     * 
     * @param passwordHash hashed password set
    */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Returns salted password. 
     * 
     * 
     * @return stored password salt
    */
    public String getPasswordSalt() {
        return passwordSalt;
    }

    /** Sets salted password. 
     * 
     * 
     * @param passwordSalt password salt set
    */
    public void setPasswordSalt(String passwordSalt) {
        this.passwordSalt = passwordSalt;
    }

    /** Returns the highest unlocked level. 
     * 
     * 
     * @return highest unlocked level
    */
    public int getHighestUnlockedLevel() {
        return highestUnlockedLevel;
    }

    /**
     * Sets the highest unlocked level, keeping it between 1 and {@value #MAX_LEVEL}.
     *
     * @param highestUnlockedLevel new highest unlocked level
     */
    public void setHighestUnlockedLevel(int highestUnlockedLevel) {
        this.highestUnlockedLevel = Math.min(MAX_LEVEL, Math.max(1, highestUnlockedLevel));
    }

    /** Returns the player's highest score. 
     * 
     * 
     * @return best score so far
    */
    public int getHighScore() {
        return highScore;
    }

    /** Sets the player's high score, keeping it at least 0. 
     * 
     * 
     * @param highscore proposed high score
    */
    public void setHighScore(int highscore) {
        this.highScore = Math.max(0, highscore);
    }

    /** Returns available reward points. 
     * 
     * 
     * @return points available for rewards
    */
    public int getPoints() {
        return points;
    }

    /**
     * Sets available reward points, keeping it at least 0.
     *
     * @param points proposed points balance
     */
    public void setPoints(int points) {
        this.points = Math.max(0, points);
    }

    /**
     * Returns total completed game sessions.
     *
     * @return total completed sessions
     */
    public int getTotalSessions() {
        return totalSessions;
    }

    /**
     * Sets total completed game sessions, keeping it at least 0.
     *
     * @param totalSessions proposed total sessions
     */
    public void setTotalSessions(int totalSessions) {
        this.totalSessions = Math.max(0, totalSessions);
    }

    /**
     * Returns total correctly typed words across sessions.
     *
     * @return total correctly typed words
     */
    public int getTotalCorrectWords() {
        return totalCorrectWords;
    }

    /**
     * Sets total correctly typed words, keeping it at least 0.
     *
     * @param totalCorrectWords proposed total correctly typed words
     */
    public void setTotalCorrectWords(int totalCorrectWords) {
        this.totalCorrectWords = Math.max(0, totalCorrectWords);
    }

    /**
     * Returns the player's best words-per-minute (WPM).
     *
     * @return best WPM achieved
     */
    public double getBestWpm() {
        return bestWpm;
    }

    /**
     * Sets the player's best WPM, keeping it at least 0.0.
     *
     * @param bestWpm proposed best WPM
     */
    public void setBestWpm(double bestWpm) {
        this.bestWpm = Math.max(0.0, bestWpm);
    }

    /**
     * Returns the player's best accuracy percentage.
     *
     * @return best accuracy percentage
     */
    public double getBestAccuracy() {
        return bestAccuracy;
    }

    /**
     * Sets the player's best accuracy, keeping it at least 0.0.
     *
     * @param bestAccuracy proposed best accuracy percentage
     */
    public void setBestAccuracy(double bestAccuracy) {
        this.bestAccuracy = Math.max(0.0, bestAccuracy);
    }

    /**
     * Returns the player's currently equipped cosmetic skin.
     *
     * @return currently equipped skin name
     */
    public String getEquippedSkin() {
        return equippedSkin;
    } 

    // AI assistance: helped write the null/blank check so invalid skin names are ignored.
    // Also helped to add unlockedSkins check so equipping a new skin also unlocks it without duplicates.
    /**
     * Equips a non-blank skin and adds it to unlockedSkins if not already present.
     *
     * @param equippedSkin skin name to equip
     */
    public void setEquippedSkin(String equippedSkin) {
        if (equippedSkin != null && !equippedSkin.isBlank()) {
            this.equippedSkin = equippedSkin;
            if (!unlockedSkins.contains(equippedSkin)) {
                unlockedSkins.add(equippedSkin);
            }
        }
    }
    

    /**
     * Returns an unmodifiable view of unlocked skins.
     *
     * @return unmodifiable list of unlocked skin names
     */
    public List<String> getUnlockedSkins() {
        return Collections.unmodifiableList(unlockedSkins);
    }

    // AI assistance: helped rebuild the skin list with "default" included first.
    // Helped with skipping any duplicates when loading or updating unlocked skins.
    /**
     * Replaces current unlockedSkins while always starting with the "default" skin,
     * ignoring null/blank names, and skipping duplicates so each valid skin appears once.
     *
     * @param unlockedSkins list of skin names to unlock
     */
    public void setUnlockedSkins(List<String> unlockedSkins) {
        this.unlockedSkins = new ArrayList<>();
        this.unlockedSkins.add("default");
        if (unlockedSkins != null) {
            for (String skin : unlockedSkins) {
                if (skin != null && !skin.isBlank() && !this.unlockedSkins.contains(skin)) {
                    this.unlockedSkins.add(skin);
                }
            }
        }
    }

    // AI assistance: helped structure the full reset of progression metrics and cosmetic skin state back to default.
    /**
     * Resets gameplay progress and skins to defaults while preserving account credentials.
     */
    public void resetStatistics() {
        this.highestUnlockedLevel = 1;
        this.highScore = 0;
        this.points = 0;
        this.totalSessions = 0;
        this.totalCorrectWords = 0;
        this.bestWpm = 0.0;
        this.bestAccuracy = 0.0;
        this.equippedSkin = "default";
        this.unlockedSkins.clear();
        this.unlockedSkins.add("default");
        this.sessionHistory.clear();
    }

    // AI assistance: helped isolate typing metrics reset from progression levels, points, high score, and skins.
    /**
     * Resets only typing-related statistics while preserving unlocked levels,
     * points, high score, cosmetic skins, and account credentials.
     */
    public void resetTypingStatistics() {
        this.totalSessions = 0;
        this.totalCorrectWords = 0;
        this.bestWpm = 0.0;
        this.bestAccuracy = 0.0;
        this.sessionHistory.clear();
    }

// AI assistance: helped structure session stat/unlock updates and null validation in recordResult.
    /**
     * Applies a finished game session result to this player's profile.
     *
     * @param result newly finished game session
     * @throws IllegalArgumentException if {@code result} is null
     */
    public void recordResult(ca.western.cs2212.keyventure.game.GameResult result) {
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }

        setTotalSessions(this.totalSessions + 1);
        setTotalCorrectWords(this.totalCorrectWords + result.correctWords());
        setPoints(this.points + result.points());
        setHighScore(Math.max(this.highScore, result.points()));
        setBestWpm(Math.max(this.bestWpm, result.wordsPerMinute()));
        setBestAccuracy(Math.max(this.bestAccuracy, result.accuracyPercent()));
        this.sessionHistory.add(result);

        if (result.completed()) {
            setHighestUnlockedLevel(Math.max(this.highestUnlockedLevel, result.levelNumber() + 1));
            awardBadges(result);
        }
    }

    // AI assistance: helped add session history tracking, getter/setter, and reset handling in Player.
    /**
     * Returns an unmodifiable view of recorded game session results.
     *
     * @return unmodifiable list of recorded {@link GameResult} entries
     */
    public List<GameResult> getSessionHistory() {
        return Collections.unmodifiableList(sessionHistory);
    }

    /**
     * Replaces recorded session history with a non-null list of results,
     * ignoring any null entries.
     *
     * @param sessionHistory list of recorded game session results
     */
    public void setSessionHistory(List<GameResult> sessionHistory) {
        this.sessionHistory = new ArrayList<>();
        if (sessionHistory != null) {
            for (GameResult entry : sessionHistory) {
                if (entry != null) {
                    this.sessionHistory.add(entry);
                }
            }
        }
    }

    /**
    * Returns the achievement badges earned by this player.
    *
    * @return read-only snapshot of earned badges
    */
    public List<String> getEarnedBadges() {
        return List.copyOf(earnedBadges);
    }

    /**
    * Restores earned badges from saved account data,
    * ignoring invalid and duplicate entries.
    *
    * @param earnedBadges saved achievement badges
    */
    public void setEarnedBadges(List<String> earnedBadges) {
        List<String> restored = new ArrayList<>();

        if (earnedBadges != null) {
            for (String badge : earnedBadges) {
                if ((STEADY_TYPIST.equals(badge)
                        || SPEED_AND_PRECISION.equals(badge))
                        && !restored.contains(badge)) {
                    restored.add(badge);
                }
            }
        }

        this.earnedBadges = restored;
    }

    /**
    * Checks whether the player has earned a specific badge.
     *
    * @param badge badge name
    * @return true if the badge has been earned
    */
    public boolean hasBadge(String badge) {
        return earnedBadges.contains(badge);
    }

    /**
    * Awards achievement badges based on a completed level.
    * Each badge can only be earned once. AI assistance: award logic.
    *
    * @param result finished level result
    */
    private void awardBadges(GameResult result) {
        if (!result.completed()) {
            return;
        }

        if (result.wordsPerMinute() >= 20
                && result.accuracyPercent() >= 90
                && !hasBadge(STEADY_TYPIST)) {
            earnedBadges.add(STEADY_TYPIST);
        }

        if (result.wordsPerMinute() >= 40
                && result.accuracyPercent() >= 95
                && !hasBadge(SPEED_AND_PRECISION)) {
            earnedBadges.add(SPEED_AND_PRECISION);
        }
    }

}