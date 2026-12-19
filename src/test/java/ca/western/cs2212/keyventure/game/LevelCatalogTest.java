/*
 * LevelCatalogTest.java
 * Purpose: JUnit 5 tests for LevelCatalog: loading levels.json, fresh copies and fallback levels (NFR15).
 * Author: Jiya (Team 5, CS2212 Fall 2026).
 * Some implementation developed with ChatGPT assistance.
 */
package ca.western.cs2212.keyventure.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for {@link LevelCatalog}.
 */
class LevelCatalogTest {

    /** Checks that the game has three levels, easy to hard. */
    @Test
    void gameHasThreeLevelsEasyToHard() {
        LevelCatalog catalog = new LevelCatalog();

        assertEquals(3, catalog.getLevelCount());
        assertEquals(Difficulty.EASY, catalog.getLevel(1).getDifficulty());
        assertEquals(Difficulty.MEDIUM, catalog.getLevel(2).getDifficulty());
        assertEquals(Difficulty.HARD, catalog.getLevel(3).getDifficulty());
    }

    /** Checks that each level has its own number and at least one opponent. */
    @Test
    void everyLevelIsNumberedAndHasOpponents() {
        LevelCatalog catalog = new LevelCatalog();

        for (int n = 1; n <= catalog.getLevelCount(); n++) {
            Level level = catalog.getLevel(n);
            assertEquals(n, level.getLevelNumber());
            assertFalse(level.getOpponents().isEmpty());
        }
    }

    /** Checks that a level's values come from the file. */
    @Test
    void levelValuesComeFromFile() {
        LevelCatalog catalog = new LevelCatalog("/levels-test.json");

        assertEquals(2, catalog.getLevelCount());
        Level first = catalog.getLevel(1);
        assertEquals(Difficulty.EASY, first.getDifficulty());
        assertEquals(7, first.getTimeLimit());
        Opponent slime = first.getOpponents().get(0);
        assertEquals("Test Slime", slime.getName());
        assertEquals(2, slime.getMaxHealth());
        assertEquals(5, slime.getPointsValue());
    }

    /** Checks that opponents keep the order they are listed in. */
    @Test
    void opponentsKeepFileOrder() {
        Level second = new LevelCatalog("/levels-test.json").getLevel(2);

        assertEquals(Difficulty.HARD, second.getDifficulty());
        assertEquals(20, second.getTimeLimit());
        assertEquals("Test Bat", second.getOpponents().get(0).getName());
        assertEquals("Test Boss", second.getOpponents().get(1).getName());
    }

    /** Checks that getting a level again gives opponents at full health. */
    @Test
    void retryStartsWithFullHealthOpponents() {
        LevelCatalog catalog = new LevelCatalog();
        Level firstTry = catalog.getLevel(1);
        Opponent hurt = firstTry.getOpponents().get(0);
        hurt.takeDamage(hurt.getMaxHealth());

        Level retry = catalog.getLevel(1);
        Opponent fresh = retry.getOpponents().get(0);

        assertNotSame(firstTry, retry);
        assertNotSame(hurt, fresh);
        assertEquals(fresh.getMaxHealth(), fresh.getCurrentHealth());
    }

    /** Checks that get levels returns every level in order. */
    @Test
    void getLevelsReturnsAllInOrder() {
        List<Level> levels = new LevelCatalog().getLevels();

        assertEquals(3, levels.size());
        for (int i = 0; i < levels.size(); i++) {
            assertEquals(i + 1, levels.get(i).getLevelNumber());
        }
    }

    /** Checks that the list from get levels can't be changed. */
    @Test
    void getLevelsListCannotBeChanged() {
        List<Level> levels = new LevelCatalog().getLevels();

        assertThrows(UnsupportedOperationException.class, () -> levels.remove(0));
    }

    /** Checks that asking for a level that doesn't exist throws. */
    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 4})
    void missingLevelNumberThrows(int number) {
        LevelCatalog catalog = new LevelCatalog();

        assertThrows(IllegalArgumentException.class, () -> catalog.getLevel(number));
    }

    /** Checks that a missing or invalid file falls back to the built-in three levels. */
    @ParameterizedTest
    @ValueSource(strings = {
        "/no-such-file.json",
        "/levels-broken.json",
        "/levels-out-of-order.json",
        "/levels-no-opponents.json",
        "/levels-bad-opponent.json",
        "/levels-bad-difficulty.json"
    })
    void invalidFileUsesBuiltInLevels(String path) {
        LevelCatalog catalog = new LevelCatalog(path);

        assertEquals(3, catalog.getLevelCount());
        assertEquals("Sprout", catalog.getLevel(1).getOpponents().get(0).getName());
    }

    /** Checks that levels.json loads without falling back to the built-in levels. */
    @Test
    void levelsJsonLoadsWithoutWarnings() {
        PrintStream originalErr = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setErr(new PrintStream(captured));
        try {
            new LevelCatalog();
        } finally {
            System.setErr(originalErr);
        }

        assertEquals("", captured.toString());
    }

    /** Checks that the built-in levels match levels.json, so the game plays the same either way. */
    @Test
    void builtInLevelsMatchLevelsJson() {
        List<Level> fromFile = new LevelCatalog().getLevels();
        List<Level> builtIn = new LevelCatalog("/no-such-file.json").getLevels();

        assertEquals(fromFile.size(), builtIn.size());
        for (int i = 0; i < fromFile.size(); i++) {
            Level a = fromFile.get(i);
            Level b = builtIn.get(i);
            assertEquals(a.getDifficulty(), b.getDifficulty());
            assertEquals(a.getTimeLimit(), b.getTimeLimit());
            assertEquals(a.getOpponents().size(), b.getOpponents().size());
            for (int j = 0; j < a.getOpponents().size(); j++) {
                Opponent x = a.getOpponents().get(j);
                Opponent y = b.getOpponents().get(j);
                assertEquals(x.getName(), y.getName());
                assertEquals(x.getMaxHealth(), y.getMaxHealth());
                assertEquals(x.getPointsValue(), y.getPointsValue());
            }
        }
    }
}
