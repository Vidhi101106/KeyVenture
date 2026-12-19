/*
 * GameSession.java
 * Purpose: runs one level attempt: words, opponents, hearts, timer, power-ups, points and the final result (Use Cases 3, 4, 10).
 * Author: Jiya (Team 5, CS2212 Fall 2026); class skeleton by Vidhi.
 * Badge integration by Vidhi.
 *  Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

import ca.western.cs2212.keyventure.account.Player;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;

/**
 * Runs one attempt at a level.
 *
 * Each correct word deals {@value #DAMAGE_PER_WORD} damage to the current opponent; a
 * defeated opponent gives its points and the next one appears. A wrong or timed-out word
 * costs a heart and a new word appears. The level is complete when every opponent is
 * defeated, and failed when hearts reach 0. Either way the result is passed to
 * {@link Player#recordResult(GameResult)}.
 *
 * This class doesn't run a clock: the game screen reports time with {@link #tick(double)}.
 * Use {@link LevelCatalog#getLevel(int)} for a fresh Level each attempt, since opponents keep their damage.
 */
public class GameSession {
    /** Hearts at the start of every level attempt, which is also the maximum (Use Cases 3 and 4). */
    public static final int MAX_HEARTS = 3;
    /** Damage one correct word deals to the current opponent. */
    public static final int DAMAGE_PER_WORD = 1;
    /** How many of each power-up the player gets per level attempt. */
    public static final int STARTING_POWER_UPS = 1;

    private final Player player;
    private final Level level;
    private final WordBank wordBank;
    private final ScoreManager scoreManager = new ScoreManager();
    private final TypingTracker typingTracker = new TypingTracker();
    private final Map<PowerUpType, Integer> powerUps = new EnumMap<>(PowerUpType.class);
    private Opponent currentOpponent;
    private TypingChallenge currentChallenge;
    private boolean heartProtected;
    private int remainingHearts;
    private int earnedPoints;
    private int defeatedOpponents;
    private boolean started;
    private boolean active;
    private boolean paused;
    private GameResult result;

    private List<String> newlyEarnedBadges = List.of();

    /**
    * Returns badges newly earned during this attempt.
    *
    * @return newly earned badge names
    */
    public List<String> getNewlyEarnedBadges() {
        return newlyEarnedBadges;
    }

    /**
     * Creates a session with its own word bank; gameplay has not started yet.
     */
    public GameSession(Player player, Level level) {
        this(player, level, new WordBank());
    }

    /**
     * Creates a session that takes words from the given word bank, so one bank can be shared.
     */
    public GameSession(Player player, Level level, WordBank wordBank) {
        if (player == null || level == null || wordBank == null) {
            throw new IllegalArgumentException("Player, level and word bank must not be null.");
        }
        this.player = player;
        this.level = level;
        this.wordBank = wordBank;
        this.remainingHearts = MAX_HEARTS;
        for (PowerUpType type : PowerUpType.values()) {
            powerUps.put(type, STARTING_POWER_UPS);
        }
    }

    /**
     * Makes this the word on screen. Any heart protection from the previous word is cleared.
     */
    public void startChallenge(TypingChallenge challenge) {
        if (challenge == null) {
            throw new IllegalArgumentException("Challenge must not be null.");
        }
        currentChallenge = challenge;
        heartProtected = false;
    }

    /**
     * Returns the word currently on screen, or null if none.
     */
    public TypingChallenge getCurrentChallenge() {
        return currentChallenge;
    }

    /**
     * Protects the current word so that missing it costs no heart.
     */
    public void activateHeartProtection() {
        heartProtected = true;
    }

    /**
     * Returns true if the current word is protected by a Health power-up.
     */
    public boolean isHeartProtected() {
        return heartProtected;
    }

    /**
     * Returns the most hearts a player can have.
     */
    public int getMaxHearts() {
        return MAX_HEARTS;
    }

    /**
     * Starts the level: the first opponent appears with its first word.
     *
     * @throws IllegalStateException if already started or the level has no opponents
     */
    public void start() {
        if (started) {
            throw new IllegalStateException("This session has already started.");
        }
        if (level.getOpponents().isEmpty()) {
            throw new IllegalStateException("Level " + level.getLevelNumber() + " has no opponents.");
        }
        started = true;
        active = true;
        beginEncounter(level.getOpponents().get(0));
    }

    /**
     * Makes this opponent the one being fought and shows a new word.
     *
     * @param opponent an opponent from this level that isn't defeated yet
     */
    public void beginEncounter(Opponent opponent) {
        requireActive();
        if (opponent == null || !level.getOpponents().contains(opponent) || opponent.isDefeated()) {
            throw new IllegalArgumentException("Opponent must be an undefeated opponent from this level.");
        }
        currentOpponent = opponent;
        showNewWord();
    }

    /**
     * Checks the player's typed word. Correct damages the opponent; wrong or too late costs a heart.
     * Either way a new word appears, unless the level just ended.
     *
     * @param input what the player typed
     * @param elapsedSeconds seconds since the current word appeared
     * @return true if the word was typed correctly in time
     * @throws IllegalStateException if the session isn't running or is paused
     */
    public boolean submitWord(String input, double elapsedSeconds) {
        requireRunning();
        if (input == null) {
            throw new IllegalArgumentException("Input must not be null.");
        }
        if (elapsedSeconds < 0 || !Double.isFinite(elapsedSeconds)) {
            throw new IllegalArgumentException("Elapsed time must be 0 or more: " + elapsedSeconds);
        }
        TypingChallenge challenge = currentChallenge;
        // tick() may already have counted some of this time, so only add what's new.
        double newTime = elapsedSeconds - challenge.getElapsedSeconds();
        if (newTime > 0) {
            challenge.addElapsedTime(newTime);
        }
        boolean correct = challenge.checkInput(input);
        typingTracker.recordInput(challenge.getTargetWord(), input, challenge.getElapsedSeconds());
        if (correct) {
            hitOpponent();
        } else {
            missWord();
        }
        return correct;
    }

    /**
     * Reports time passing on the current word. When its time runs out the player loses
     * a heart and a new word appears. Ignored while paused or when the session isn't running.
     *
     * @param seconds time since the last tick
     * @return true if the current word just timed out
     */
    public boolean tick(double seconds) {
        if (seconds < 0 || !Double.isFinite(seconds)) {
            throw new IllegalArgumentException("Seconds must be 0 or more: " + seconds);
        }
        if (!active || paused) {
            return false;
        }
        currentChallenge.addElapsedTime(seconds);
        if (currentChallenge.isExpired()) {
            missWord();
            return true;
        }
        return false;
    }

    /**
     * Deducts one heart after a missed or timed-out word. If the word is protected by a
     * Health power-up, the protection is used up instead and no heart is lost. Hearts never
     * go below 0, and reaching 0 during play fails the level.
     */
    public void loseHeart() {
        if (heartProtected) {
            heartProtected = false;
            return;
        }
        remainingHearts = Math.max(0, remainingHearts - 1);
        if (remainingHearts == 0 && active) {
            failLevel();
        }
    }

    /**
     * Uses one power-up of this type on the current word, if one is left and it can be used now.
     *
     * @return true if the power-up was applied and used up; false leaves the count unchanged
     */
    public boolean activatePowerUp(PowerUpType powerUpType) {
        if (powerUpType == null) {
            throw new IllegalArgumentException("Power-up type must not be null.");
        }
        if (!active || paused || getPowerUpCount(powerUpType) == 0) {
            return false;
        }
        PowerUp powerUp = switch (powerUpType) {
            case EXTRA_TIME -> new ExtraTimePowerUp();
            case HEALTH -> new HealthPowerUp();
        };
        if (!powerUp.canActivate(this)) {
            return false;
        }
        powerUp.activate(this);
        powerUps.merge(powerUpType, -1, Integer::sum);
        return true;
    }

    /**
     * Returns how many power-ups of this type are left.
     */
    public int getPowerUpCount(PowerUpType powerUpType) {
        if (powerUpType == null) {
            throw new IllegalArgumentException("Power-up type must not be null.");
        }
        return powerUps.get(powerUpType);
    }

    /**
     * Pauses play: time and typed words are not counted until {@link #resume()}.
     */
    public void pause() {
        if (active) {
            paused = true;
        }
    }

    /**
     * Continues play after {@link #pause()}.
     */
    public void resume() {
        paused = false;
    }

    /**
     * Ends the level as won and records the result. Called automatically when the last
     * opponent is defeated; calling it again returns the same result.
     *
     * @throws IllegalStateException if not started or opponents remain
     */
    public GameResult completeLevel() {
        if (result != null) {
            return result;
        }
        if (!started) {
            throw new IllegalStateException("This session has not started.");
        }
        if (!level.allOpponentsDefeated()) {
            throw new IllegalStateException("The level isn't complete while opponents remain.");
        }
        return finish(true);
    }

    /**
     * Ends the level as lost, keeping the points and statistics so far. Called automatically
     * when hearts reach 0; the game screen can also call it when the player quits.
     * Calling it again returns the same result.
     *
     * @throws IllegalStateException if not started
     */
    public GameResult failLevel() {
        if (result != null) {
            return result;
        }
        if (!started) {
            throw new IllegalStateException("This session has not started.");
        }
        return finish(false);
    }

    /** @return remaining player hearts */
    public int getRemainingHearts() {
        return remainingHearts;
    }

    /** @return points earned in the current session */
    public int getEarnedPoints() {
        return earnedPoints;
    }

    /** @return the current level */
    public Level getLevel() {
        return level;
    }

    /** @return session player */
    public Player getPlayer() {
        return player;
    }

    /** @return the opponent being fought, or null before start */
    public Opponent getCurrentOpponent() {
        return currentOpponent;
    }

    /** @return how many opponents have been defeated */
    public int getDefeatedOpponentCount() {
        return defeatedOpponents;
    }

    /** @return live typing statistics (WPM, accuracy, errors) for this attempt */
    public TypingTracker getTypingTracker() {
        return typingTracker;
    }

    /** @return true from start until the level is completed or failed */
    public boolean isActive() {
        return active;
    }

    /** @return true while paused */
    public boolean isPaused() {
        return paused;
    }

    /** @return true once the level has been completed or failed */
    public boolean isOver() {
        return result != null;
    }

    /** @return the final result, or null while the level is still going */
    public GameResult getResult() {
        return result;
    }

    /**
     * Damages the current opponent; moves on to the next opponent or completes the level.
     */
    private void hitOpponent() {
        currentOpponent.takeDamage(DAMAGE_PER_WORD);
        if (!currentOpponent.isDefeated()) {
            showNewWord();
            return;
        }
        earnedPoints += scoreManager.calculateOpponentPoints(currentOpponent);
        defeatedOpponents++;
        if (level.allOpponentsDefeated()) {
            completeLevel();
        } else {
            beginEncounter(nextUndefeatedOpponent());
        }
    }

    /**
     * Costs a heart for a wrong or timed-out word, then shows a new word if still playing.
     */
    private void missWord() {
        loseHeart();
        if (active) {
            showNewWord();
        }
    }

    /**
     * Shows a new random word at this level's difficulty and time limit.
     */
    private void showNewWord() {
        startChallenge(new TypingChallenge(wordBank.getRandomWord(level.getDifficulty()), level.getTimeLimit()));
    }

    /**
     * Returns the first opponent in level order that isn't defeated.
     */
    private Opponent nextUndefeatedOpponent() {
        for (Opponent opponent : level.getOpponents()) {
            if (!opponent.isDefeated()) {
                return opponent;
            }
        }
        throw new IllegalStateException("Every opponent is already defeated.");
    }

    /**
     * Stops play, builds the result and gives it to the player. AI assistance: badge tracking.
     */
    private GameResult finish(boolean completed) {
        active = false;
        paused = false;
        currentChallenge = null;
        heartProtected = false;
        result = typingTracker.createResult(level.getLevelNumber(), earnedPoints, completed);
        List<String> previousBadges = player.getEarnedBadges();

        player.recordResult(result);

        newlyEarnedBadges = player.getEarnedBadges().stream()
                .filter(badge -> !previousBadges.contains(badge))
                .toList();
        return result;
    }

    /**
     * Throws unless the level has started and hasn't ended.
     */
    private void requireActive() {
        if (!active) {
            throw new IllegalStateException("The level isn't being played.");
        }
    }

    /**
     * Throws unless the level is being played and isn't paused.
     */
    private void requireRunning() {
        requireActive();
        if (paused) {
            throw new IllegalStateException("The game is paused.");
        }
    }
}