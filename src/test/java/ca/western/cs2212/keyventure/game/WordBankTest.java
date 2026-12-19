/*
 * WordBankTest.java
 * Purpose: JUnit 5 tests for WordBank: word files, random picks, fallbacks and validation (NFR15).
 * Author: Jiya (Team 5, CS2212 Fall 2026).
 * Some implementation developed with ChatGPT assistance.
 */
package ca.western.cs2212.keyventure.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link WordBank}.
 */
class WordBankTest {

    // ---- the real word files ----

    /** Checks that every difficulty has words. */
    @Test
    void everyDifficultyHasWords() {
        WordBank bank = new WordBank(new Random(1));
        for (Difficulty difficulty : Difficulty.values()) {
            assertFalse(bank.getWords(difficulty).isEmpty(), difficulty + " has no words");
        }
    }

    /** Checks that easy words are short and lowercase. */
    @Test
    void easyWordsAreShortAndLowercase() {
        for (String word : new WordBank().getWords(Difficulty.EASY)) {
            assertTrue(word.length() <= 5, "too long for EASY: " + word);
            assertEquals(word.toLowerCase(), word, "EASY words should be lowercase: " + word);
        }
    }

    /** Checks that random word comes from the right difficulty. */
    @Test
    void randomWordComesFromTheRightDifficulty() {
        WordBank bank = new WordBank(new Random(1));
        for (Difficulty difficulty : Difficulty.values()) {
            List<String> pool = bank.getWords(difficulty);
            for (int i = 0; i < 50; i++) {
                assertTrue(pool.contains(bank.getRandomWord(difficulty)));
            }
        }
    }

    /** Checks that same word is never given twice in arow. */
    @Test
    void sameWordIsNeverGivenTwiceInARow() {
        WordBank bank = new WordBank(new Random(1));
        String previous = bank.getRandomWord(Difficulty.MEDIUM);
        for (int i = 0; i < 200; i++) {
            String next = bank.getRandomWord(Difficulty.MEDIUM);
            assertNotEquals(previous, next);
            previous = next;
        }
    }

    /** Checks that same seed gives same words. */
    @Test
    void sameSeedGivesSameWords() {
        WordBank first = new WordBank(new Random(42));
        WordBank second = new WordBank(new Random(42));
        for (int i = 0; i < 20; i++) {
            assertEquals(first.getRandomWord(Difficulty.HARD), second.getRandomWord(Difficulty.HARD));
        }
    }

    /** Checks that word list cannot be modified. */
    @Test
    void wordListCannotBeModified() {
        WordBank bank = new WordBank();
        assertThrows(UnsupportedOperationException.class,
                () -> bank.getWords(Difficulty.EASY).add("cheat"));
    }

    // ---- JSON parsing and fallbacks (files in src/test/resources) ----

    /** Checks that blanks nulls and duplicates are skipped and whitespace trimmed. */
    @Test
    void blanksNullsAndDuplicatesAreSkippedAndWhitespaceTrimmed() {
        WordBank bank = new WordBank("/wordbank-test.json", new Random(1));
        assertEquals(List.of("alpha", "beta", "delta"), bank.getWords(Difficulty.EASY));
    }

    /** Checks that empty list uses built in words. */
    @Test
    void emptyListUsesBuiltInWords() {
        WordBank bank = new WordBank("/wordbank-test.json", new Random(1));
        assertFalse(bank.getWords(Difficulty.MEDIUM).isEmpty());
    }

    /** Checks that missing difficulty uses built in words. */
    @Test
    void missingDifficultyUsesBuiltInWords() {
        WordBank bank = new WordBank("/wordbank-test.json", new Random(1));
        assertFalse(bank.getWords(Difficulty.HARD).isEmpty());
    }

    /** Checks that missing file uses built in words for every difficulty. */
    @Test
    void missingFileUsesBuiltInWordsForEveryDifficulty() {
        WordBank bank = new WordBank("/no-such-file.json", new Random(1));
        for (Difficulty difficulty : Difficulty.values()) {
            assertFalse(bank.getWords(difficulty).isEmpty());
        }
    }

    /** Checks that broken json uses built in words instead of crashing. */
    @Test
    void brokenJsonUsesBuiltInWordsInsteadOfCrashing() {
        WordBank bank = new WordBank("/wordbank-broken.json", new Random(1));
        for (Difficulty difficulty : Difficulty.values()) {
            assertFalse(bank.getWords(difficulty).isEmpty());
        }
    }

    /** Checks that single word pool repeats that word. */
    @Test
    void singleWordPoolRepeatsThatWord() {
        WordBank bank = new WordBank("/wordbank-single.json", new Random(1));
        assertEquals("only", bank.getRandomWord(Difficulty.EASY));
        assertEquals("only", bank.getRandomWord(Difficulty.EASY));
    }

    // ---- invalid input ----

    /** Checks that null difficulty is rejected. */
    @Test
    void nullDifficultyIsRejected() {
        WordBank bank = new WordBank();
        assertThrows(IllegalArgumentException.class, () -> bank.getRandomWord(null));
        assertThrows(IllegalArgumentException.class, () -> bank.getWords(null));
    }

    /** Checks that null random is rejected. */
    @Test
    void nullRandomIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new WordBank((Random) null));
    }
}
