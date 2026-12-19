/*
 * TypingChallenge.java
 * Purpose: one word or phrase to type before time runs out; checks input and counts errors (Use Cases 3, 13).
 * Author: Jiya; class skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

/**
 * One word or phrase the player must type before time runs out.
 *
 * Input must match the target exactly (case-sensitive). Errors are counted per
 * character: every wrong, missing or extra character is one error. This class doesn't
 * run a clock; the game loop reports time with {@link #addElapsedTime(double)}, so
 * paused time is never counted.
 */
public class TypingChallenge {
    private final String targetWord;
    private double timeLimitSeconds;
    private double elapsedSeconds;
    private int errorCount;

    /**
     * Creates a challenge with no time used yet.
     *
     * @param timeLimit seconds allowed, greater than 0
     */
    public TypingChallenge(String targetWord, double timeLimit) {
        if (targetWord == null || targetWord.isEmpty()) {
            throw new IllegalArgumentException("Target word must not be empty.");
        }
        if (!(timeLimit > 0) || !Double.isFinite(timeLimit)) {
            throw new IllegalArgumentException("Time limit must be greater than 0: " + timeLimit);
        }
        this.targetWord = targetWord;
        this.timeLimitSeconds = timeLimit;
    }

    /**
     * Checks one submitted attempt and adds its character errors to the error count.
     *
     * @return true if the input matches the target and time hasn't run out
     */
    public boolean checkInput(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input must not be null.");
        }
        errorCount += countCharacterErrors(input);
        return !isExpired() && input.equals(targetWord);
    }

    /**
     * Adds time spent on this challenge.
     */
    public void addElapsedTime(double seconds) {
        if (seconds < 0 || !Double.isFinite(seconds)) {
            throw new IllegalArgumentException("Elapsed time must be 0 or more: " + seconds);
        }
        elapsedSeconds += seconds;
    }

    /**
     * Gives the player more time on this challenge (used by the Extra Time power-up).
     */
    public void extendTimeLimit(double seconds) {
        if (!(seconds > 0) || !Double.isFinite(seconds)) {
            throw new IllegalArgumentException("Extra time must be greater than 0: " + seconds);
        }
        timeLimitSeconds += seconds;
    }

    /**
     * Returns true once the time used reaches the time limit.
     */
    public boolean isExpired() {
        return elapsedSeconds >= timeLimitSeconds;
    }

    /**
     * Returns seconds left, never below 0.
     */
    public double getRemainingSeconds() {
        return Math.max(0, timeLimitSeconds - elapsedSeconds);
    }

    /**
     * Returns seconds used so far.
     */
    public double getElapsedSeconds() {
        return elapsedSeconds;
    }

    /**
     * Returns seconds allowed for this challenge.
     */
    public double getTimeLimit() {
        return timeLimitSeconds;
    }

    /** @return total character errors across all attempts */
    public int getErrorCount() {
        return errorCount;
    }

    /** @return the word or phrase to type */
    public String getTargetWord() {
        return targetWord;
    }

    /**
     * Counts wrong, missing and extra characters, comparing position by position.
     */
    private int countCharacterErrors(String input) {
        int overlap = Math.min(targetWord.length(), input.length());
        int errors = Math.abs(targetWord.length() - input.length());
        for (int i = 0; i < overlap; i++) {
            if (targetWord.charAt(i) != input.charAt(i)) {
                errors++;
            }
        }
        return errors;
    }
}
