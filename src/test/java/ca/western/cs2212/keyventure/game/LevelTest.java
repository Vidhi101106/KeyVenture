/*
 * LevelTest.java
 * Purpose: JUnit 5 tests for Level: settings, validation and opponent tracking (NFR15).
 * Author: Jiya (Team 5, CS2212 Fall 2026).
 * Some implementation developed with ChatGPT assistance.
 */
package ca.western.cs2212.keyventure.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Level}.
 */
class LevelTest {

    /** Checks that level stores its settings. */
    @Test
    void levelStoresItsSettings() {
        Opponent ant = new Opponent("Ant", 2, 10);
        Opponent bee = new Opponent("Bee", 3, 20);
        Level level = new Level(2, Difficulty.MEDIUM, 90, List.of(ant, bee));

        assertEquals(2, level.getLevelNumber());
        assertEquals(Difficulty.MEDIUM, level.getDifficulty());
        assertEquals(90, level.getTimeLimit());
        assertEquals(2, level.getOpponents().size());
        assertSame(ant, level.getOpponents().get(0));
        assertSame(bee, level.getOpponents().get(1));
    }

    /** Checks that three argument constructor has no opponents. */
    @Test
    void threeArgumentConstructorHasNoOpponents() {
        Level level = new Level(1, Difficulty.EASY, 60);
        assertTrue(level.getOpponents().isEmpty());
    }

    /** Checks that changing the original list does not change the level. */
    @Test
    void changingTheOriginalListDoesNotChangeTheLevel() {
        List<Opponent> opponents = new ArrayList<>(List.of(new Opponent("Ant", 2, 10)));
        Level level = new Level(1, Difficulty.EASY, 60, opponents);
        opponents.add(new Opponent("Bee", 3, 20));
        assertEquals(1, level.getOpponents().size());
    }

    /** Checks that opponent list cannot be modified. */
    @Test
    void opponentListCannotBeModified() {
        Level level = new Level(1, Difficulty.EASY, 60, List.of(new Opponent("Ant", 2, 10)));
        assertThrows(UnsupportedOperationException.class,
                () -> level.getOpponents().add(new Opponent("Bee", 3, 20)));
    }

    /** Checks that all opponents defeated only when every one is defeated. */
    @Test
    void allOpponentsDefeatedOnlyWhenEveryOneIsDefeated() {
        Opponent ant = new Opponent("Ant", 1, 10);
        Opponent bee = new Opponent("Bee", 1, 20);
        Level level = new Level(1, Difficulty.EASY, 60, List.of(ant, bee));

        assertFalse(level.allOpponentsDefeated());
        ant.takeDamage(1);
        assertFalse(level.allOpponentsDefeated());
        bee.takeDamage(1);
        assertTrue(level.allOpponentsDefeated());
    }

    /** Checks that invalid settings are rejected. */
    @Test
    void invalidSettingsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Level(0, Difficulty.EASY, 60));
        assertThrows(IllegalArgumentException.class, () -> new Level(1, null, 60));
        assertThrows(IllegalArgumentException.class, () -> new Level(1, Difficulty.EASY, 0));
    }

    /** Checks that invalid opponent lists are rejected. */
    @Test
    void invalidOpponentListsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Level(1, Difficulty.EASY, 60, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Level(1, Difficulty.EASY, 60, Arrays.asList(new Opponent("Ant", 2, 10), null)));
    }
}
