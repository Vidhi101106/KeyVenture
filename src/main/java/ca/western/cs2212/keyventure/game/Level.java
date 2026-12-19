/*
 * Level.java
 * Purpose: one level's settings: number, difficulty, time limit and opponents (Use Cases 11, 13).
 * Author: Jiya; class skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

import java.util.List;

/**
 * One level's settings: its number, difficulty, time limit and the opponents to defeat.
 */
public class Level {
    private final int levelNumber;
    private final Difficulty difficulty;
    private final int timeLimit;
    private final List<Opponent> opponents;

    /**
     * Creates a level with no opponents yet.
     */
    public Level(int number, Difficulty difficulty, int timeLimit) {
        this(number, difficulty, timeLimit, List.of());
    }

    /**
     * Creates a level with its opponents.
     *
     * @param number level number, starting at 1
     * @param timeLimit seconds allowed, at least 1
     * @param opponents opponents in the order they are faced
     */
    public Level(int number, Difficulty difficulty, int timeLimit, List<Opponent> opponents) {
        if (number < 1) {
            throw new IllegalArgumentException("Level number must be at least 1: " + number);
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty must not be null.");
        }
        if (timeLimit < 1) {
            throw new IllegalArgumentException("Time limit must be at least 1 second: " + timeLimit);
        }
        if (opponents == null || opponents.stream().anyMatch(o -> o == null)) {
            throw new IllegalArgumentException("Opponents must not be null or contain null.");
        }
        this.levelNumber = number;
        this.difficulty = difficulty;
        this.timeLimit = timeLimit;
        this.opponents = List.copyOf(opponents);
    }

    /** @return the opponents in order; the list can't be changed, but the opponents can take damage */
    public List<Opponent> getOpponents() {
        return opponents;
    }

    /**
     * Returns true once every opponent in this level is defeated.
     */
    public boolean allOpponentsDefeated() {
        return opponents.stream().allMatch(Opponent::isDefeated);
    }

    /** @return time limit in seconds */
    public int getTimeLimit() {
        return timeLimit;
    }

    /** @return the level number, starting at 1 */
    public int getLevelNumber() {
        return levelNumber;
    }

    /** @return the level's difficulty */
    public Difficulty getDifficulty() {
        return difficulty;
    }
}
