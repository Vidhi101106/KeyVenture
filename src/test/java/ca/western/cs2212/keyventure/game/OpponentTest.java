/*
 * OpponentTest.java
 * Purpose: JUnit 5 tests for Opponent: damage, defeat and input validation (NFR15).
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
 * Tests for {@link Opponent}.
 */
class OpponentTest {

    /** Checks that new opponent starts at full health. */
    @Test
    void newOpponentStartsAtFullHealth() {
        Opponent bee = new Opponent("Bee", 3, 20);
        assertEquals("Bee", bee.getName());
        assertEquals(3, bee.getMaxHealth());
        assertEquals(3, bee.getCurrentHealth());
        assertEquals(20, bee.getPointsValue());
        assertFalse(bee.isDefeated());
    }

    /** Checks that damage reduces health. */
    @Test
    void damageReducesHealth() {
        Opponent bee = new Opponent("Bee", 3, 20);
        bee.takeDamage(1);
        assertEquals(2, bee.getCurrentHealth());
        assertFalse(bee.isDefeated());
    }

    /** Checks that opponent is defeated at zero health. */
    @Test
    void opponentIsDefeatedAtZeroHealth() {
        Opponent bee = new Opponent("Bee", 2, 20);
        bee.takeDamage(1);
        bee.takeDamage(1);
        assertEquals(0, bee.getCurrentHealth());
        assertTrue(bee.isDefeated());
    }

    /** Checks that overkill damage stops health at zero. */
    @Test
    void overkillDamageStopsHealthAtZero() {
        Opponent bee = new Opponent("Bee", 2, 20);
        bee.takeDamage(5);
        assertEquals(0, bee.getCurrentHealth());
        assertTrue(bee.isDefeated());
    }

    /** Checks that damage after defeat has no effect. */
    @Test
    void damageAfterDefeatHasNoEffect() {
        Opponent bee = new Opponent("Bee", 1, 20);
        bee.takeDamage(1);
        bee.takeDamage(1);
        assertEquals(0, bee.getCurrentHealth());
        assertTrue(bee.isDefeated());
    }

    /** Checks that zero or negative damage is rejected. */
    @Test
    void zeroOrNegativeDamageIsRejected() {
        Opponent bee = new Opponent("Bee", 3, 20);
        assertThrows(IllegalArgumentException.class, () -> bee.takeDamage(0));
        assertThrows(IllegalArgumentException.class, () -> bee.takeDamage(-1));
        assertEquals(3, bee.getCurrentHealth());
    }

    /** Checks that zero point opponent is allowed. */
    @Test
    void zeroPointOpponentIsAllowed() {
        assertEquals(0, new Opponent("Dummy", 1, 0).getPointsValue());
    }

    /** Checks that invalid constructor arguments are rejected. */
    @Test
    void invalidConstructorArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Opponent(null, 3, 20));
        assertThrows(IllegalArgumentException.class, () -> new Opponent("  ", 3, 20));
        assertThrows(IllegalArgumentException.class, () -> new Opponent("Bee", 0, 20));
        assertThrows(IllegalArgumentException.class, () -> new Opponent("Bee", 3, -1));
    }
}
