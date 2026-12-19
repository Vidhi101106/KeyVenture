/*
 * TypingChallengeTest.java
 * Purpose: JUnit 5 tests for TypingChallenge: input checking, error counting and timing (NFR15).
 * Author: Jiya (Team 5, CS2212 Fall 2026).
 * Some implementation developed with ChatGPT assistance.
 */
package ca.western.cs2212.keyventure.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link TypingChallenge}.
 */
class TypingChallengeTest {

    private static final double DELTA = 1e-9;

    // ---- checkInput ----

    /** Checks that exact match is correct. */
    @Test
    void exactMatchIsCorrect() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        assertTrue(challenge.checkInput("apple"));
        assertEquals(0, challenge.getErrorCount());
    }

    /** Checks that wrong characters are incorrect and counted. */
    @Test
    void wrongCharactersAreIncorrectAndCounted() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        assertFalse(challenge.checkInput("appxx"));
        assertEquals(2, challenge.getErrorCount());
    }

    /** Checks that missing and extra characters count as errors. */
    @Test
    void missingAndExtraCharactersCountAsErrors() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        assertFalse(challenge.checkInput("app"));
        assertEquals(2, challenge.getErrorCount());
        assertFalse(challenge.checkInput("apples"));
        assertEquals(3, challenge.getErrorCount());
    }

    /** Checks that matching is case sensitive. */
    @Test
    void matchingIsCaseSensitive() {
        TypingChallenge challenge = new TypingChallenge("Apple", 10);
        assertFalse(challenge.checkInput("apple"));
        assertEquals(1, challenge.getErrorCount());
    }

    /** Checks that phrases with spaces work. */
    @Test
    void phrasesWithSpacesWork() {
        TypingChallenge challenge = new TypingChallenge("red apple", 10);
        assertTrue(challenge.checkInput("red apple"));
    }

    /** Checks that retry after mistake can still succeed. */
    @Test
    void retryAfterMistakeCanStillSucceed() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        // Positional compare: a-p-[l≠p]-[e≠l]-[missing e] = 3 errors
        assertFalse(challenge.checkInput("aple"));
        assertTrue(challenge.checkInput("apple"));
        assertEquals(3, challenge.getErrorCount());
    }

    /** Checks that null input is rejected. */
    @Test
    void nullInputIsRejected() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        assertThrows(IllegalArgumentException.class, () -> challenge.checkInput(null));
    }

    // ---- timing ----

    /** Checks that new challenge is not expired. */
    @Test
    void newChallengeIsNotExpired() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        assertFalse(challenge.isExpired());
        assertEquals(10, challenge.getRemainingSeconds(), DELTA);
    }

    /** Checks that time adds up until expired. */
    @Test
    void timeAddsUpUntilExpired() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        challenge.addElapsedTime(4);
        challenge.addElapsedTime(5.5);
        assertFalse(challenge.isExpired());
        assertEquals(0.5, challenge.getRemainingSeconds(), DELTA);

        challenge.addElapsedTime(0.5);
        assertTrue(challenge.isExpired());
        assertEquals(0, challenge.getRemainingSeconds(), DELTA);
    }

    /** Checks that remaining time never goes below zero. */
    @Test
    void remainingTimeNeverGoesBelowZero() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        challenge.addElapsedTime(15);
        assertEquals(0, challenge.getRemainingSeconds(), DELTA);
        assertEquals(15, challenge.getElapsedSeconds(), DELTA);
    }

    /** Checks that correct input after expiry does not count. */
    @Test
    void correctInputAfterExpiryDoesNotCount() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        challenge.addElapsedTime(10);
        assertFalse(challenge.checkInput("apple"));
    }

    /** Checks that invalid elapsed time is rejected. */
    @Test
    void invalidElapsedTimeIsRejected() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        assertThrows(IllegalArgumentException.class, () -> challenge.addElapsedTime(-1));
        assertThrows(IllegalArgumentException.class, () -> challenge.addElapsedTime(Double.NaN));
        assertEquals(0, challenge.getElapsedSeconds(), DELTA);
    }

    /** Checks that extending the time limit gives more time. */
    @Test
    void extendingTheTimeLimitGivesMoreTime() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        challenge.addElapsedTime(10);
        assertTrue(challenge.isExpired());
        challenge.extendTimeLimit(5);
        assertFalse(challenge.isExpired());
        assertEquals(15, challenge.getTimeLimit(), DELTA);
        assertEquals(5, challenge.getRemainingSeconds(), DELTA);
    }

    /** Checks that invalid extra time is rejected. */
    @Test
    void invalidExtraTimeIsRejected() {
        TypingChallenge challenge = new TypingChallenge("apple", 10);
        assertThrows(IllegalArgumentException.class, () -> challenge.extendTimeLimit(0));
        assertThrows(IllegalArgumentException.class, () -> challenge.extendTimeLimit(-2));
        assertThrows(IllegalArgumentException.class, () -> challenge.extendTimeLimit(Double.NaN));
        assertEquals(10, challenge.getTimeLimit(), DELTA);
    }

    // ---- constructor ----

    /** Checks that invalid constructor arguments are rejected. */
    @Test
    void invalidConstructorArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TypingChallenge(null, 10));
        assertThrows(IllegalArgumentException.class, () -> new TypingChallenge("", 10));
        assertThrows(IllegalArgumentException.class, () -> new TypingChallenge("apple", 0));
        assertThrows(IllegalArgumentException.class, () -> new TypingChallenge("apple", -5));
        assertThrows(IllegalArgumentException.class, () -> new TypingChallenge("apple", Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new TypingChallenge("apple", Double.POSITIVE_INFINITY));
    }
}
