/*
 * GameResult.java
 * Purpose: immutable summary of a finished level attempt (score, WPM, accuracy, errors) for the results screen.
 * Author: Vidhi.
 * AI assistance: ChatGPT contributed to the implementation.
 */
package ca.western.cs2212.keyventure.game;

/**
 * Stores the final performance statistics for a level attempt.
 * Results cannot be modified once created.
 */
public record GameResult(
        int levelNumber,
        int points,
        boolean completed,
        double wordsPerMinute,
        double accuracyPercent,
        int errorCount,
        double peakWPM,
        int correctWords,
        double elapsedSeconds,
        int attempts,
        int correctCharacters,
        int totalCharacters
) {
}
