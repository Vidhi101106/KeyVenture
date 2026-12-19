/*
 * LevelCatalog.java
 * Purpose: defines the game's levels (difficulty, time per word, opponents), loaded from levels.json (Use Cases 11, 13).
 * Author: Jiya
 * Code algorithm and structure planned by Jiya; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The game's levels, read from {@code /levels.json} on the classpath:
 * {"levels": [{"number": 1, "difficulty": "easy", "timeLimit": 10,
 *              "opponents": [{"name": "Sprout", "health": 3, "points": 10}]}]}
 * {@code timeLimit} is the seconds allowed to type each word. Levels must be numbered
 * 1, 2, 3... in order, and each needs at least one opponent. If the file is missing or
 * any level is invalid, a built-in set of levels is used instead so the game can still run.
 *
 * Opponents take damage during play, so every call returns new Level and Opponent
 * objects; a retry always starts with every opponent at full health.
 */
public class LevelCatalog {
    private static final String DEFAULT_PATH = "/levels.json";

    private static final List<LevelSpec> FALLBACK_LEVELS = List.of(
            new LevelSpec(1, "easy", 10, List.of(
                    new OpponentSpec("Sprout", 3, 10),
                    new OpponentSpec("Beetle", 3, 10),
                    new OpponentSpec("Mushroom Guard", 4, 20))),
            new LevelSpec(2, "medium", 10, List.of(
                    new OpponentSpec("Goblin Scout", 4, 20),
                    new OpponentSpec("Rock Golem", 5, 25),
                    new OpponentSpec("Shadow Wolf", 5, 30))),
            new LevelSpec(3, "hard", 15, List.of(
                    new OpponentSpec("Ice Wraith", 5, 40),
                    new OpponentSpec("Storm Knight", 6, 45),
                    new OpponentSpec("Ancient Dragon", 8, 75))));

    private final List<LevelSpec> levels;

    /**
     * Creates a catalog loaded from levels.json.
     */
    public LevelCatalog() {
        this(DEFAULT_PATH);
    }

    /**
     * Creates a catalog from any classpath JSON file. Package-private so tests can use
     * their own level files.
     */
    LevelCatalog(String resourcePath) {
        this.levels = load(resourcePath);
    }

    /**
     * Returns how many levels the game has.
     */
    public int getLevelCount() {
        return levels.size();
    }

    /**
     * Returns a new copy of the level, with every opponent at full health.
     *
     * @param levelNumber from 1 to {@link #getLevelCount()}
     */
    public Level getLevel(int levelNumber) {
        if (levelNumber < 1 || levelNumber > levels.size()) {
            throw new IllegalArgumentException("No level " + levelNumber + "; levels are 1 to "
                    + levels.size() + ".");
        }
        return build(levels.get(levelNumber - 1));
    }

    /**
     * Returns new copies of every level, in order.
     */
    public List<Level> getLevels() {
        List<Level> all = new ArrayList<>();
        for (LevelSpec spec : levels) {
            all.add(build(spec));
        }
        return List.copyOf(all);
    }

    /**
     * Reads and checks the file, or returns the built-in levels if that fails.
     */
    private static List<LevelSpec> load(String path) {
        try (InputStream in = LevelCatalog.class.getResourceAsStream(path)) {
            if (in == null) {
                System.err.println("LevelCatalog: " + path + " not found; using built-in levels.");
                return FALLBACK_LEVELS;
            }
            LevelFile file = new ObjectMapper().readValue(in, LevelFile.class);
            return validate(file == null ? null : file.levels());
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("LevelCatalog: could not use " + path + ": " + e.getMessage()
                    + "; using built-in levels.");
            return FALLBACK_LEVELS;
        }
    }

    /**
     * Checks numbering and builds each level once, so bad values fail at load time, not mid-game.
     */
    private static List<LevelSpec> validate(List<LevelSpec> specs) {
        if (specs == null || specs.isEmpty()) {
            throw new IllegalArgumentException("no levels listed");
        }
        for (int i = 0; i < specs.size(); i++) {
            LevelSpec spec = specs.get(i);
            if (spec == null || spec.number() != i + 1) {
                throw new IllegalArgumentException("levels must be numbered 1, 2, 3... in order");
            }
            if (spec.opponents() == null || spec.opponents().isEmpty()) {
                throw new IllegalArgumentException("level " + spec.number() + " has no opponents");
            }
            build(spec);
        }
        return List.copyOf(specs);
    }

    /**
     * Creates a fresh Level, with fresh Opponents, from its description.
     */
    private static Level build(LevelSpec spec) {
        List<Opponent> opponents = new ArrayList<>();
        for (OpponentSpec o : spec.opponents()) {
            if (o == null) {
                throw new IllegalArgumentException("level " + spec.number() + " has an empty opponent");
            }
            opponents.add(new Opponent(o.name(), o.health(), o.points()));
        }
        return new Level(spec.number(), parseDifficulty(spec.difficulty()), spec.timeLimit(), opponents);
    }

    /**
     * Turns "easy", "medium" or "hard" (any case) into a Difficulty.
     */
    private static Difficulty parseDifficulty(String name) {
        if (name == null) {
            throw new IllegalArgumentException("difficulty is missing");
        }
        try {
            return Difficulty.valueOf(name.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown difficulty \"" + name + "\"");
        }
    }

    /** The whole levels.json file. */
    private record LevelFile(List<LevelSpec> levels) { }

    /** One level as written in levels.json. */
    private record LevelSpec(int number, String difficulty, int timeLimit, List<OpponentSpec> opponents) { }

    /** One opponent as written in levels.json. */
    private record OpponentSpec(String name, int health, int points) { }
}
