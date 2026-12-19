/*
 * ScoreManagerTest.java
 * Purpose: JUnit 5 tests for ScoreManager: normal, boundary and failure scoring cases (NFR15).
 * Author: Jiya (Team 5, CS2212 Fall 2026).
 * Some implementation developed with ChatGPT assistance.
 */
package ca.western.cs2212.keyventure.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ScoreManager}.
 */
class ScoreManagerTest {

    private ScoreManager scoreManager;

    /** Creates fresh test objects before each test. */
    @BeforeEach
    void setUp() {
        scoreManager = new ScoreManager();
    }

    // ---- calculateOpponentPoints ----

    /** Checks that opponent points equals its point value. */
    @Test
    void opponentPointsEqualsItsPointValue() {
        Opponent bee = new Opponent("Bee", 4, 20);
        assertEquals(20, scoreManager.calculateOpponentPoints(bee));
    }

    /** Checks that opponent worth zero points scores zero. */
    @Test
    void opponentWorthZeroPointsScoresZero() {
        Opponent practiceDummy = new Opponent("Dummy", 1, 0);
        assertEquals(0, scoreManager.calculateOpponentPoints(practiceDummy));
    }

    /** Checks that null opponent is rejected. */
    @Test
    void nullOpponentIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> scoreManager.calculateOpponentPoints(null));
    }

    /** Checks that opponent with negative points cannot be created. */
    @Test
    void opponentWithNegativePointsCannotBeCreated() {
        // Opponent rejects negative points, so ScoreManager never sees one.
        assertThrows(IllegalArgumentException.class, () -> new Opponent("Broken", 4, -5));
    }

    // ---- calculateLevelPoints ----

    /** Checks that full level sums all defeated opponents. */
    @Test
    void fullLevelSumsAllDefeatedOpponents() {
        List<Opponent> defeated = List.of(
                new Opponent("Ant", 4, 10),
                new Opponent("Bee", 4, 20),
                new Opponent("Bird", 4, 30),
                new Opponent("Bush", 4, 40));
        assertEquals(100, scoreManager.calculateLevelPoints(defeated));
    }

    /** Checks that partial level only counts opponents defeated so far. */
    @Test
    void partialLevelOnlyCountsOpponentsDefeatedSoFar() {
        // Matches the Level Failed wireframe: 2 of 4 opponents defeated.
        List<Opponent> defeated = List.of(
                new Opponent("Ant", 4, 30),
                new Opponent("Bee", 4, 30));
        assertEquals(60, scoreManager.calculateLevelPoints(defeated));
    }

    /** Checks that no opponents defeated scores zero. */
    @Test
    void noOpponentsDefeatedScoresZero() {
        assertEquals(0, scoreManager.calculateLevelPoints(new ArrayList<>()));
    }

    /** Checks that same opponent listed twice is only counted once. */
    @Test
    void sameOpponentListedTwiceIsOnlyCountedOnce() {
        Opponent bee = new Opponent("Bee", 4, 20);
        Opponent ant = new Opponent("Ant", 4, 10);
        assertEquals(30, scoreManager.calculateLevelPoints(Arrays.asList(bee, ant, bee)));
    }

    /** Checks that two different opponents with same name both count. */
    @Test
    void twoDifferentOpponentsWithSameNameBothCount() {
        Opponent firstBee = new Opponent("Bee", 4, 20);
        Opponent secondBee = new Opponent("Bee", 4, 20);
        assertEquals(40, scoreManager.calculateLevelPoints(List.of(firstBee, secondBee)));
    }

    /** Checks that null list is rejected. */
    @Test
    void nullListIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> scoreManager.calculateLevelPoints(null));
    }

    /** Checks that list containing null is rejected. */
    @Test
    void listContainingNullIsRejected() {
        List<Opponent> defeated = Arrays.asList(new Opponent("Bee", 4, 20), null);
        assertThrows(IllegalArgumentException.class,
                () -> scoreManager.calculateLevelPoints(defeated));
    }

    /** Checks that total too large for int is rejected. */
    @Test
    void totalTooLargeForIntIsRejected() {
        List<Opponent> defeated = List.of(
                new Opponent("Giant", 4, Integer.MAX_VALUE),
                new Opponent("Bee", 4, 1));
        assertThrows(ArithmeticException.class,
                () -> scoreManager.calculateLevelPoints(defeated));
    }
}
