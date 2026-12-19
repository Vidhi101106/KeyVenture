/*
 * GameSessionTest.java
 * Purpose: JUnit 5 tests for GameSession: words, opponents, hearts, timer, power-ups and results (NFR15).
 * Author: Jiya (Team 5, CS2212 Fall 2026).
 * Some implementation developed with ChatGPT assistance.
 */
package ca.western.cs2212.keyventure.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.western.cs2212.keyventure.account.Player;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link GameSession}.
 */
class GameSessionTest {

    private static final int TIME_LIMIT = 10;

    private RecordingPlayer player;
    private Opponent ant;
    private Opponent bee;
    private GameSession session;

    /** Player that keeps the results it is given instead of saving them. */
    private static class RecordingPlayer extends Player {
        private GameResult recorded;
        private int recordCalls;

        /** Creates a test player. */
        RecordingPlayer() {
            super("tester");
        }

        /** Remembers the result. */
        @Override
        public void recordResult(GameResult result) {
            recorded = result;
            recordCalls++;
        }
    }

    /** Creates a level with Ant (2 health, 10 points) then Bee (1 health, 20 points). */
    @BeforeEach
    void setUp() {
        player = new RecordingPlayer();
        ant = new Opponent("Ant", 2, 10);
        bee = new Opponent("Bee", 1, 20);
        Level level = new Level(1, Difficulty.EASY, TIME_LIMIT, List.of(ant, bee));
        session = new GameSession(player, level, new WordBank(new Random(1)));
    }

    /** Types the current word correctly with no time used. */
    private boolean typeCorrectly() {
        return session.submitWord(session.getCurrentChallenge().getTargetWord(), 0);
    }

    /** Types the current word wrong with no time used. */
    private boolean typeWrong() {
        return session.submitWord(session.getCurrentChallenge().getTargetWord() + "x", 0);
    }

    // ---- Starting ----

    /** Checks that a new session has full hearts, one of each power-up and isn't running. */
    @Test
    void newSessionHasFullHeartsAndPowerUps() {
        assertEquals(GameSession.MAX_HEARTS, session.getRemainingHearts());
        assertEquals(1, session.getPowerUpCount(PowerUpType.EXTRA_TIME));
        assertEquals(1, session.getPowerUpCount(PowerUpType.HEALTH));
        assertFalse(session.isActive());
        assertFalse(session.isOver());
        assertNull(session.getCurrentChallenge());
    }

    /** Checks that start shows the first opponent and a word with the level's time limit. */
    @Test
    void startShowsFirstOpponentAndWord() {
        session.start();

        assertTrue(session.isActive());
        assertSame(ant, session.getCurrentOpponent());
        assertNotNull(session.getCurrentChallenge());
        assertEquals(TIME_LIMIT, session.getCurrentChallenge().getTimeLimit());
    }

    /** Checks that starting twice throws. */
    @Test
    void startingTwiceThrows() {
        session.start();

        assertThrows(IllegalStateException.class, session::start);
    }

    /** Checks that a level with no opponents can't start. */
    @Test
    void levelWithNoOpponentsCannotStart() {
        GameSession empty = new GameSession(player, new Level(1, Difficulty.EASY, 10), new WordBank(new Random(1)));

        assertThrows(IllegalStateException.class, empty::start);
    }

    /** Checks that typing before start throws. */
    @Test
    void submittingBeforeStartThrows() {
        assertThrows(IllegalStateException.class, () -> session.submitWord("cat", 1));
    }

    /** Checks that null constructor arguments throw. */
    @Test
    void nullConstructorArgumentsThrow() {
        Level level = new Level(1, Difficulty.EASY, 10);
        WordBank words = new WordBank(new Random(1));

        assertThrows(IllegalArgumentException.class, () -> new GameSession(null, level, words));
        assertThrows(IllegalArgumentException.class, () -> new GameSession(player, null, words));
        assertThrows(IllegalArgumentException.class, () -> new GameSession(player, level, null));
    }

    // ---- Typing and opponents ----

    /** Checks that a correct word damages the opponent and shows a new word. */
    @Test
    void correctWordDamagesOpponentAndShowsNewWord() {
        session.start();
        TypingChallenge first = session.getCurrentChallenge();

        assertTrue(typeCorrectly());

        assertEquals(1, ant.getCurrentHealth());
        assertNotSame(first, session.getCurrentChallenge());
        assertEquals(GameSession.MAX_HEARTS, session.getRemainingHearts());
    }

    /** Checks that defeating an opponent gives its points and brings the next opponent. */
    @Test
    void defeatingOpponentGivesPointsAndNextOpponent() {
        session.start();
        typeCorrectly();
        typeCorrectly();

        assertTrue(ant.isDefeated());
        assertEquals(10, session.getEarnedPoints());
        assertEquals(1, session.getDefeatedOpponentCount());
        assertSame(bee, session.getCurrentOpponent());
    }

    /** Checks that defeating every opponent completes the level and records the result. */
    @Test
    void defeatingAllOpponentsCompletesLevel() {
        session.start();
        typeCorrectly();
        typeCorrectly();
        typeCorrectly();

        assertTrue(session.isOver());
        assertFalse(session.isActive());
        assertNull(session.getCurrentChallenge());
        GameResult result = session.getResult();
        assertTrue(result.completed());
        assertEquals(1, result.levelNumber());
        assertEquals(30, result.points());
        assertSame(result, player.recorded);
        assertEquals(1, player.recordCalls);
    }

    /** Checks that the result carries the typing statistics. */
    @Test
    void resultHasTypingStatistics() {
        session.start();
        typeWrong();
        typeCorrectly();
        typeCorrectly();
        typeCorrectly();

        GameResult result = session.getResult();
        assertEquals(4, result.attempts());
        assertEquals(3, result.correctWords());
        assertTrue(result.errorCount() > 0);
        assertTrue(result.accuracyPercent() < 100);
    }

    /** Checks that a wrong word costs a heart and shows a new word. */
    @Test
    void wrongWordCostsHeartAndShowsNewWord() {
        session.start();
        TypingChallenge first = session.getCurrentChallenge();

        assertFalse(typeWrong());

        assertEquals(GameSession.MAX_HEARTS - 1, session.getRemainingHearts());
        assertNotSame(first, session.getCurrentChallenge());
        assertEquals(2, ant.getCurrentHealth());
    }

    /** Checks that a correct word typed after time runs out counts as a miss. */
    @Test
    void correctWordTooLateCountsAsMiss() {
        session.start();
        String word = session.getCurrentChallenge().getTargetWord();

        assertFalse(session.submitWord(word, TIME_LIMIT + 1));

        assertEquals(GameSession.MAX_HEARTS - 1, session.getRemainingHearts());
        assertEquals(2, ant.getCurrentHealth());
    }

    /** Checks that losing every heart fails the level, keeping points earned so far. */
    @Test
    void losingAllHeartsFailsLevel() {
        session.start();
        typeCorrectly();
        typeCorrectly();
        typeWrong();
        typeWrong();
        typeWrong();

        assertTrue(session.isOver());
        assertEquals(0, session.getRemainingHearts());
        GameResult result = session.getResult();
        assertFalse(result.completed());
        assertEquals(10, result.points());
        assertSame(result, player.recorded);
    }

    /** Checks that negative or invalid elapsed time is rejected. */
    @Test
    void invalidElapsedTimeThrows() {
        session.start();

        assertThrows(IllegalArgumentException.class, () -> session.submitWord("cat", -1));
        assertThrows(IllegalArgumentException.class, () -> session.submitWord("cat", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> session.submitWord(null, 1));
    }

    // ---- Timer and pause ----

    /** Checks that a tick before time runs out changes nothing. */
    @Test
    void tickBeforeTimeoutKeepsWord() {
        session.start();
        TypingChallenge word = session.getCurrentChallenge();

        assertFalse(session.tick(TIME_LIMIT - 1));

        assertSame(word, session.getCurrentChallenge());
        assertEquals(1, word.getRemainingSeconds());
    }

    /** Checks that running out of time costs a heart and shows a new word. */
    @Test
    void timeoutCostsHeartAndShowsNewWord() {
        session.start();
        TypingChallenge word = session.getCurrentChallenge();

        assertTrue(session.tick(TIME_LIMIT));

        assertEquals(GameSession.MAX_HEARTS - 1, session.getRemainingHearts());
        assertNotSame(word, session.getCurrentChallenge());
    }

    /** Checks that time counted by tick isn't counted again on submit. */
    @Test
    void tickTimeIsNotCountedTwice() {
        session.start();
        String word = session.getCurrentChallenge().getTargetWord();
        session.tick(6);

        assertTrue(session.submitWord(word, 6));
    }

    /** Checks that a paused game ignores time and rejects typing until resumed. */
    @Test
    void pausedGameIgnoresTimeAndTyping() {
        session.start();
        session.pause();

        assertTrue(session.isPaused());
        assertFalse(session.tick(100));
        assertThrows(IllegalStateException.class, this::typeCorrectly);
        assertFalse(session.activatePowerUp(PowerUpType.EXTRA_TIME));

        session.resume();
        assertFalse(session.isPaused());
        assertTrue(typeCorrectly());
    }

    /** Checks that ticks after the level ends are ignored. */
    @Test
    void tickAfterLevelEndsIsIgnored() {
        session.start();
        session.failLevel();

        assertFalse(session.tick(100));
    }

    // ---- Power-ups ----

    /** Checks that Extra Time adds time to the current word and is used up. */
    @Test
    void extraTimeAddsTimeAndIsUsedUp() {
        session.start();

        assertTrue(session.activatePowerUp(PowerUpType.EXTRA_TIME));

        assertEquals(TIME_LIMIT + ExtraTimePowerUp.EXTRA_SECONDS, session.getCurrentChallenge().getTimeLimit());
        assertEquals(0, session.getPowerUpCount(PowerUpType.EXTRA_TIME));
        assertFalse(session.activatePowerUp(PowerUpType.EXTRA_TIME));
    }

    /** Checks that Health stops the next miss from costing a heart. */
    @Test
    void healthBlocksNextMiss() {
        session.start();

        assertTrue(session.activatePowerUp(PowerUpType.HEALTH));
        typeWrong();

        assertEquals(GameSession.MAX_HEARTS, session.getRemainingHearts());
        assertEquals(0, session.getPowerUpCount(PowerUpType.HEALTH));
        typeWrong();
        assertEquals(GameSession.MAX_HEARTS - 1, session.getRemainingHearts());
    }

    /** Checks that a power-up that can't be used now isn't used up. */
    @Test
    void unusablePowerUpIsNotUsedUp() {
        assertFalse(session.activatePowerUp(PowerUpType.HEALTH));
        assertEquals(1, session.getPowerUpCount(PowerUpType.HEALTH));

        session.start();
        session.getCurrentChallenge().addElapsedTime(TIME_LIMIT);
        assertFalse(session.activatePowerUp(PowerUpType.EXTRA_TIME));
        assertEquals(1, session.getPowerUpCount(PowerUpType.EXTRA_TIME));
    }

    /** Checks that a null power-up type throws. */
    @Test
    void nullPowerUpTypeThrows() {
        assertThrows(IllegalArgumentException.class, () -> session.activatePowerUp(null));
        assertThrows(IllegalArgumentException.class, () -> session.getPowerUpCount(null));
    }

    // ---- Ending ----

    /** Checks that quitting with failLevel ends the level once and keeps the same result. */
    @Test
    void failLevelEndsOnceAndKeepsResult() {
        session.start();
        typeCorrectly();
        typeCorrectly();

        GameResult result = session.failLevel();

        assertFalse(result.completed());
        assertEquals(10, result.points());
        assertSame(result, session.failLevel());
        assertSame(result, session.completeLevel());
        assertEquals(1, player.recordCalls);
    }

    /** Checks that completing a level with opponents left throws. */
    @Test
    void completingWithOpponentsLeftThrows() {
        session.start();

        assertThrows(IllegalStateException.class, session::completeLevel);
    }

    /** Checks that ending a level that never started throws. */
    @Test
    void endingBeforeStartThrows() {
        assertThrows(IllegalStateException.class, session::completeLevel);
        assertThrows(IllegalStateException.class, session::failLevel);
    }

    /** Checks that beginEncounter rejects opponents not in the level or already defeated. */
    @Test
    void beginEncounterRejectsWrongOpponents() {
        session.start();
        typeCorrectly();
        typeCorrectly();

        assertThrows(IllegalArgumentException.class, () -> session.beginEncounter(new Opponent("Stranger", 1, 1)));
        assertThrows(IllegalArgumentException.class, () -> session.beginEncounter(ant));
        assertThrows(IllegalArgumentException.class, () -> session.beginEncounter(null));
    }
}
