/*
 * StatisticsManager.java
 * Purpose: Calculates overall player performance statistics
 *          from recorded gameplay results.
 * Author: Vidhi (Team 5, CS2212 Fall 2026).
 * Implementation developed with ChatGPT assistance.
 */

package ca.western.cs2212.keyventure.game;

import java.util.List;

/**
 * Calculates aggregate performance statistics across
 * a player's recorded level attempts.
 */
public class StatisticsManager {

    private final List<GameResult> history;

    /**
     * Creates a statistics manager using a snapshot
     * of the player's gameplay history.
     *
     * @param history recorded level results
     */
    public StatisticsManager(List<GameResult> history) {
        if (history == null) {
            throw new IllegalArgumentException(
                    "Game history cannot be null");
        }

        this.history = List.copyOf(history);
    }

    /** Returns the time-weighted average typing speed. */
    public double getAverageWPM() {
        double totalTime = getTotalTimePlayed();

        if (totalTime == 0) {
            return 0.0;
        }

        double weightedWPM = 0.0;

        for (GameResult result : history) {
            weightedWPM += result.wordsPerMinute()
                    * result.elapsedSeconds();
        }

        return weightedWPM / totalTime;
    }

    /** Returns the highest recorded typing speed. */
    public double getPeakWPM() {
        double peak = 0.0;

        for (GameResult result : history) {
            peak = Math.max(peak, result.peakWPM());
        }

        return peak;
    }

    /** Returns overall character-level accuracy. */
    public double getAccuracy() {
        long correct = 0;
        long total = 0;

        for (GameResult result : history) {
            correct += result.correctCharacters();
            total += result.totalCharacters();
        }

        if (total == 0) {
            return 0.0;
        }

        return (double) correct / total * 100.0;
    }

    /** Returns the highest score earned in one attempt. */
    public int getHighestScore() {
        int highest = 0;

        for (GameResult result : history) {
            highest = Math.max(highest, result.points());
        }

        return highest;
    }

    /** Returns total recorded playing time in seconds. */
    public double getTotalTimePlayed() {
        double total = 0.0;

        for (GameResult result : history) {
            total += result.elapsedSeconds();
        }

        return total;
    }

    /** Returns the total number of recorded typing errors. */
    public int getTotalErrors() {
        int total = 0;

        for (GameResult result : history) {
            total += result.errorCount();
        }

        return total;
    }

    /** Returns the total number of correctly typed words. */
    public int getCorrectWords() {
        int total = 0;

        for (GameResult result : history) {
            total += result.correctWords();
        }

        return total;
    }

    /** Returns the highest level attempted by the player. */
    public int getHighestLevelReached() {
        int highest = 0;

        for (GameResult result : history) {
            highest = Math.max(highest,
                    result.levelNumber());
        }

        return highest;
    }
}
