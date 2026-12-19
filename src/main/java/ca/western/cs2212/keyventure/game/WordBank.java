/*
 * WordBank.java
 * Purpose: supplies random words and phrases by difficulty, loaded from words.json (Use Case 13).
 * Author: Jiya; class skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Supplies words and phrases to type, grouped by difficulty.
 *
 * Words are read from {@code /words.json} on the classpath, which maps each difficulty
 * to a list of entries: {@code {"easy": [...], "medium": [...], "hard": [...]}}.
 * Blank entries and duplicates are skipped. If the file is missing or invalid, or a
 * difficulty has no words, a small built-in list is used instead so the game can still run.
 */
public class WordBank {
    private static final String DEFAULT_PATH = "/words.json";

    private static final Map<Difficulty, List<String>> FALLBACK_WORDS = Map.of(
            Difficulty.EASY, List.of("cat", "sun", "tree", "fish", "star"),
            Difficulty.MEDIUM, List.of("castle", "dragon", "forest", "rocket", "planet"),
            Difficulty.HARD, List.of("extraordinary", "constellation", "Practice makes perfect"));

    private final Map<Difficulty, List<String>> words = new EnumMap<>(Difficulty.class);
    private final Map<Difficulty, String> lastWord = new EnumMap<>(Difficulty.class);
    private final String resourcePath;
    private final Random random;

    /**
     * Creates a word bank loaded from words.json.
     */
    public WordBank() {
        this(new Random());
    }

    /**
     * Creates a word bank loaded from words.json, using the given source of randomness.
     *
     * @param random source of randomness; pass a seeded Random for repeatable results
     */
    public WordBank(Random random) {
        this(DEFAULT_PATH, random);
    }

    /**
     * Creates a word bank from any classpath JSON file. Package-private so tests can use
     * their own word files.
     */
    WordBank(String resourcePath, Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null.");
        }
        this.resourcePath = resourcePath;
        this.random = random;
        loadWords();
    }

    /**
     * Picks a random word for the difficulty. The same word is never returned twice
     * in a row for one difficulty, unless it's the only word available.
     */
    public String getRandomWord(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty must not be null.");
        }
        List<String> pool = words.get(difficulty);
        String previous = lastWord.get(difficulty);
        String word;
        do {
            word = pool.get(random.nextInt(pool.size()));
        } while (pool.size() > 1 && word.equals(previous));
        lastWord.put(difficulty, word);
        return word;
    }

    /**
     * Returns all words for the difficulty, read-only.
     */
    public List<String> getWords(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty must not be null.");
        }
        return words.get(difficulty);
    }

    /**
     * (Re)loads every difficulty's word list from the JSON file.
     */
    public void loadWords() {
        Map<String, List<String>> json = readJson(resourcePath);
        for (Difficulty difficulty : Difficulty.values()) {
            List<String> loaded = clean(json.get(difficulty.name().toLowerCase(Locale.ROOT)));
            if (loaded.isEmpty()) {
                System.err.println("WordBank: no " + difficulty + " words in " + resourcePath
                        + "; using built-in words.");
                loaded = FALLBACK_WORDS.get(difficulty);
            }
            words.put(difficulty, loaded);
        }
        lastWord.clear();
    }

    /**
     * Returns the parsed file, or an empty map if it's missing or not valid JSON.
     */
    private static Map<String, List<String>> readJson(String path) {
        try (InputStream in = WordBank.class.getResourceAsStream(path)) {
            if (in == null) {
                return Map.of();
            }
            Map<String, List<String>> json = new ObjectMapper().readValue(in, new TypeReference<>() { });
            return json == null ? Map.of() : json;
        } catch (IOException e) {
            System.err.println("WordBank: could not read " + path + ": " + e.getMessage());
            return Map.of();
        }
    }

    /**
     * Trims entries and drops nulls, blanks and duplicates.
     */
    private static List<String> clean(List<String> entries) {
        if (entries == null) {
            return List.of();
        }
        Set<String> cleaned = new LinkedHashSet<>();
        for (String entry : entries) {
            if (entry != null && !entry.isBlank()) {
                cleaned.add(entry.strip());
            }
        }
        return List.copyOf(cleaned);
    }
}
