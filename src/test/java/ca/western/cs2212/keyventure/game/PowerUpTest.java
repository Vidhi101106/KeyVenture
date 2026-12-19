/*
 * PowerUpTest.java
 * Purpose: JUnit 5 tests for the Extra Time and Health power-ups and GameSession heart rules (NFR15).
 * Author: Jiya (Team 5, CS2212 Fall 2026).
 * Some implementation developed with ChatGPT assistance.
 */
package ca.western.cs2212.keyventure.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.western.cs2212.keyventure.account.Player;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ExtraTimePowerUp}, {@link HealthPowerUp} and the GameSession hearts
 * and heart-protection rules they rely on.
 */
class PowerUpTest {

    private static final double DELTA = 1e-9;

    private GameSession session;
    private TypingChallenge challenge;
    private final ExtraTimePowerUp extraTime = new ExtraTimePowerUp();
    private final HealthPowerUp health = new HealthPowerUp();

    /** Creates fresh test objects before each test. */
    @BeforeEach
    void setUp() {
        Level level = new Level(1, Difficulty.EASY, 60, List.of(new Opponent("Ant", 3, 10)));
        session = new GameSession(new Player("tester"), level);
        challenge = new TypingChallenge("apple", 10);
    }

    /** Checks that types are correct. */
    @Test
    void typesAreCorrect() {
        assertEquals(PowerUpType.EXTRA_TIME, extraTime.getType());
        assertEquals(PowerUpType.HEALTH, health.getType());
    }

    // ---- Extra Time ----

    /** Checks that extra time adds five seconds. */
    @Test
    void extraTimeAddsFiveSeconds() {
        session.startChallenge(challenge);
        challenge.addElapsedTime(8);
        extraTime.activate(session);
        assertEquals(15, challenge.getTimeLimit(), DELTA);
        assertEquals(7, challenge.getRemainingSeconds(), DELTA);
    }

    /** Checks that extra time can be used more than once. */
    @Test
    void extraTimeCanBeUsedMoreThanOnce() {
        session.startChallenge(challenge);
        extraTime.activate(session);
        extraTime.activate(session);
        assertEquals(20, challenge.getTimeLimit(), DELTA);
    }

    /** Checks that extra time unavailable with no word on screen. */
    @Test
    void extraTimeUnavailableWithNoWordOnScreen() {
        assertFalse(extraTime.canActivate(session));
        assertThrows(IllegalStateException.class, () -> extraTime.activate(session));
    }

    /** Checks that extra time unavailable after time runs out. */
    @Test
    void extraTimeUnavailableAfterTimeRunsOut() {
        session.startChallenge(challenge);
        challenge.addElapsedTime(10);
        assertFalse(extraTime.canActivate(session));
        assertThrows(IllegalStateException.class, () -> extraTime.activate(session));
        assertEquals(10, challenge.getTimeLimit(), DELTA);
    }

    // ---- Health ----

    /** Checks that health power up stops the next heart loss. */
    @Test
    void healthPowerUpStopsTheNextHeartLoss() {
        session.startChallenge(challenge);
        health.activate(session);
        assertTrue(session.isHeartProtected());

        session.loseHeart();
        assertEquals(GameSession.MAX_HEARTS, session.getRemainingHearts());
        assertFalse(session.isHeartProtected());
    }

    /** Checks that health power up only blocks one miss. */
    @Test
    void healthPowerUpOnlyBlocksOneMiss() {
        session.startChallenge(challenge);
        health.activate(session);
        session.loseHeart();
        session.loseHeart();
        assertEquals(GameSession.MAX_HEARTS - 1, session.getRemainingHearts());
    }

    /** Checks that health power up cannot be stacked on the same word. */
    @Test
    void healthPowerUpCannotBeStackedOnTheSameWord() {
        session.startChallenge(challenge);
        health.activate(session);
        assertFalse(health.canActivate(session));
        assertThrows(IllegalStateException.class, () -> health.activate(session));
    }

    /** Checks that unused health power up does not carry to the next word. */
    @Test
    void unusedHealthPowerUpDoesNotCarryToTheNextWord() {
        session.startChallenge(challenge);
        health.activate(session);
        session.startChallenge(new TypingChallenge("pear", 10));
        assertFalse(session.isHeartProtected());
        session.loseHeart();
        assertEquals(GameSession.MAX_HEARTS - 1, session.getRemainingHearts());
    }

    /** Checks that health power up unavailable with no word or after time runs out. */
    @Test
    void healthPowerUpUnavailableWithNoWordOrAfterTimeRunsOut() {
        assertFalse(health.canActivate(session));
        session.startChallenge(challenge);
        challenge.addElapsedTime(10);
        assertFalse(health.canActivate(session));
    }

    /** Checks that null session is never activatable. */
    @Test
    void nullSessionIsNeverActivatable() {
        assertFalse(extraTime.canActivate(null));
        assertFalse(health.canActivate(null));
    }

    // ---- GameSession hearts ----

    /** Checks that session starts with three hearts. */
    @Test
    void sessionStartsWithThreeHearts() {
        assertEquals(3, GameSession.MAX_HEARTS);
        assertEquals(3, session.getRemainingHearts());
        assertEquals(3, session.getMaxHearts());
    }

    /** Checks that hearts never go below zero. */
    @Test
    void heartsNeverGoBelowZero() {
        for (int i = 0; i < 5; i++) {
            session.loseHeart();
        }
        assertEquals(0, session.getRemainingHearts());
    }

    /** Checks that null challenge is rejected. */
    @Test
    void nullChallengeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> session.startChallenge(null));
    }
}
