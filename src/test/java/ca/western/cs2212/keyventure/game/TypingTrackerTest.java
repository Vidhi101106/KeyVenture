
/*
 * TypingTrackerTest.java
 * Purpose: Tests typing performance calculations and validation.
 * Author: Vidhi (Team 5, CS2212 Fall 2026).
 */

package ca.western.cs2212.keyventure.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TypingTrackerTest {

    private TypingTracker tracker;
    private static final double DELTA = 0.0001;

    @BeforeEach
    void setUp() {
        tracker = new TypingTracker();
    }

    @Test
    void emptyTrackerReturnsZero() {
        assertEquals(0, tracker.calculateWPM(), DELTA);
        assertEquals(0, tracker.calculateAccuracy(), DELTA);
        assertEquals(0, tracker.getErrors());
        assertEquals(0, tracker.getAttempts());
        assertEquals(0, tracker.getPeakWPM(), DELTA);
    }

    @Test
    void correctInputHasPerfectAccuracy() {
        tracker.recordInput("apple", "apple", 5);

        assertEquals(100, tracker.calculateAccuracy(), DELTA);
        assertEquals(0, tracker.getErrors());
        assertEquals(5, tracker.getCorrectCharacters());
        assertEquals(1, tracker.getCorrectWords());
    }

    @Test
    void incorrectCharactersAreCounted() {
        tracker.recordInput("apple", "appxx", 5);

        assertEquals(2, tracker.getErrors());
        assertEquals(60, tracker.calculateAccuracy(), DELTA);
    }

    @Test
    void missingCharactersAreCounted() {
        tracker.recordInput("apple", "app", 5);

        assertEquals(2, tracker.getErrors());
        assertEquals(60, tracker.calculateAccuracy(), DELTA);
    }

    @Test
    void extraCharactersAreCounted() {
        tracker.recordInput("apple", "apples", 5);

        assertEquals(1, tracker.getErrors());
        assertEquals(5, tracker.getCorrectCharacters());
        assertEquals(6, tracker.getTotalCharacters());
    }

    @Test
    void emptyInputCountsMissingCharacters() {
        tracker.recordInput("apple", "", 5);

        assertEquals(5, tracker.getErrors());
        assertEquals(0, tracker.calculateAccuracy(), DELTA);
    }

    @Test
    void inputIsCaseSensitive() {
        tracker.recordInput("Apple", "apple", 5);

        assertEquals(1, tracker.getErrors());
        assertEquals(80, tracker.calculateAccuracy(), DELTA);
    }

    @Test
    void calculatesWPMCorrectly() {
        tracker.recordInput("apple", "apple", 5);

        assertEquals(12, tracker.calculateWPM(), DELTA);
    }

    @Test
    void tracksPeakWPM() {
        tracker.recordInput("apple", "apple", 5);
        tracker.recordInput("apple", "apple", 2);

        assertEquals(30, tracker.getPeakWPM(), DELTA);
    }

    @Test
    void accumulatesMultipleAttempts() {
        tracker.recordInput("apple", "apple", 5);
        tracker.recordInput("apple", "appxx", 5);

        assertEquals(2, tracker.getAttempts());
        assertEquals(2, tracker.getErrors());
        assertEquals(80, tracker.calculateAccuracy(), DELTA);
        assertEquals(10, tracker.getElapsedSeconds(), DELTA);
    }

    @Test
    void countsCorrectWordsInPhrase() {
        tracker.recordInput("red apple", "red apple", 5);

        assertEquals(2, tracker.getCorrectWords());
    }

    @Test
    void zeroElapsedTimeDoesNotDivideByZero() {
        tracker.recordInput("apple", "apple", 0);

        assertEquals(0, tracker.calculateWPM(), DELTA);
    }

    @Test
    void rejectsNullInput() {
        assertThrows(IllegalArgumentException.class,
                () -> tracker.recordInput(null, "apple", 5));

        assertThrows(IllegalArgumentException.class,
                () -> tracker.recordInput("apple", null, 5));
    }

    @Test
    void rejectsInvalidElapsedTime() {
        assertThrows(IllegalArgumentException.class,
                () -> tracker.recordInput("apple", "apple", -1));

        assertThrows(IllegalArgumentException.class,
                () -> tracker.recordInput("apple", "apple", Double.NaN));

        assertThrows(IllegalArgumentException.class,
                () -> tracker.recordInput("apple", "apple",
                        Double.POSITIVE_INFINITY));
    }

    @Test
    void createsCorrectGameResult() {
        tracker.recordInput("apple", "apple", 5);

        GameResult result = tracker.createResult(1, 100, true);

        assertEquals(1, result.levelNumber());
        assertEquals(100, result.points());
        assertTrue(result.completed());
        assertEquals(12, result.wordsPerMinute(), DELTA);
        assertEquals(100, result.accuracyPercent(), DELTA);
        assertEquals(0, result.errorCount());
        assertEquals(1, result.attempts());
        assertEquals(5, result.correctCharacters());
        assertEquals(5, result.totalCharacters());
    }
}
