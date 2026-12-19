
/*
 * StatisticsManagerTest.java
 * Purpose: Tests aggregate player performance statistics.
 * Author: Vidhi (Team 5, CS2212 Fall 2026).
 * Developed with ChatGPT assistance.
 */

package ca.western.cs2212.keyventure.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsManagerTest {

    private StatisticsManager manager;
    private GameResult first;
    private GameResult second;

    private static final double DELTA = 0.0001;

    @BeforeEach
    void setUp() {
        first = new GameResult(
                1, 100, true,
                20, 80, 25,
                30, 15, 60, 20,
                100, 125
        );

        second = new GameResult(
                2, 200, false,
                40, 100, 0,
                50, 40, 120, 40,
                400, 400
        );

        manager = new StatisticsManager(
                List.of(first, second));
    }

    @Test
    void emptyHistoryReturnsZero() {
        StatisticsManager empty =
                new StatisticsManager(List.of());

        assertEquals(0, empty.getAverageWPM(), DELTA);
        assertEquals(0, empty.getPeakWPM(), DELTA);
        assertEquals(0, empty.getAccuracy(), DELTA);
        assertEquals(0, empty.getHighestScore());
        assertEquals(0, empty.getTotalTimePlayed(), DELTA);
        assertEquals(0, empty.getTotalErrors());
        assertEquals(0, empty.getCorrectWords());
        assertEquals(0, empty.getHighestLevelReached());
    }

    @Test
    void calculatesWeightedAverageWPM() {
        assertEquals(100.0 / 3.0,
                manager.getAverageWPM(), DELTA);
    }

    @Test
    void returnsHighestPeakWPM() {
        assertEquals(50, manager.getPeakWPM(), DELTA);
    }

    @Test
    void calculatesOverallAccuracy() {
        assertEquals(500.0 / 525.0 * 100,
                manager.getAccuracy(), DELTA);
    }

    @Test
    void returnsHighestScore() {
        assertEquals(200, manager.getHighestScore());
    }

    @Test
    void calculatesTotalPlayingTime() {
        assertEquals(180,
                manager.getTotalTimePlayed(), DELTA);
    }

    @Test
    void calculatesTotalErrors() {
        assertEquals(25, manager.getTotalErrors());
    }

    @Test
    void calculatesTotalCorrectWords() {
        assertEquals(55, manager.getCorrectWords());
    }

    @Test
    void returnsHighestLevelAttempted() {
        assertEquals(2, manager.getHighestLevelReached());
    }

    @Test
    void handlesZeroElapsedTime() {
        GameResult result = new GameResult(
                1, 0, false,
                0, 0, 0,
                0, 0, 0, 0,
                0, 0
        );

        StatisticsManager zero =
                new StatisticsManager(List.of(result));

        assertEquals(0, zero.getAverageWPM(), DELTA);
        assertEquals(0, zero.getAccuracy(), DELTA);
    }

    @Test
    void rejectsNullHistory() {
        assertThrows(IllegalArgumentException.class,
                () -> new StatisticsManager(null));
    }

    @Test
    void protectsHistoryFromExternalChanges() {
        List<GameResult> history = new ArrayList<>();
        history.add(first);

        StatisticsManager snapshot =
                new StatisticsManager(history);

        history.add(second);

        assertEquals(100, snapshot.getHighestScore());
        assertEquals(1, snapshot.getHighestLevelReached());
    }

    @Test
    void aggregatesActualTypingTrackerResults() {
        TypingTracker tracker = new TypingTracker();

        tracker.recordInput("apple", "apple", 5);
        tracker.recordInput("apple", "app", 5);

        GameResult result =
                tracker.createResult(1, 100, true);

        StatisticsManager stats =
                new StatisticsManager(List.of(result));

        assertEquals(80, stats.getAccuracy(), DELTA);
        assertEquals(9.6, stats.getAverageWPM(), DELTA);
        assertEquals(12, stats.getPeakWPM(), DELTA);
        assertEquals(2, stats.getTotalErrors());
        assertEquals(10, stats.getTotalTimePlayed(), DELTA);
    }
}

