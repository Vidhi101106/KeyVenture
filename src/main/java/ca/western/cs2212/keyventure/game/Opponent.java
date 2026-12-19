/*
 * Opponent.java
 * Purpose: an enemy the player defeats by typing words; tracks its health (Use Case 3).
 * Author: Jiya; class skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

/**
 * An enemy the player defeats by typing words. Each correct word deals damage;
 * the opponent is defeated when its health reaches 0.
 */
public class Opponent {
    private final String name;
    private final int maxHealth;
    private int currentHealth;
    private final int pointsValue;

    /**
     * Creates an opponent at full health.
     *
     * @param health starting health, at least 1
     * @param points points awarded when defeated, 0 or more
     */
    public Opponent(String name, int health, int points) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Opponent name must not be blank.");
        }
        if (health < 1) {
            throw new IllegalArgumentException("Opponent health must be at least 1: " + health);
        }
        if (points < 0) {
            throw new IllegalArgumentException("Opponent points must not be negative: " + points);
        }
        this.name = name;
        this.maxHealth = health;
        this.currentHealth = health;
        this.pointsValue = points;
    }

    /**
     * Reduces health, stopping at 0. Has no effect once the opponent is defeated.
     *
     * @param amount damage to deal, at least 1
     */
    public void takeDamage(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Damage must be at least 1: " + amount);
        }
        currentHealth = Math.max(0, currentHealth - amount);
    }

    /**
     * Returns true once health reaches 0.
     */
    public boolean isDefeated() {
        return currentHealth == 0;
    }

    /** @return points awarded when this opponent is defeated */
    public int getPointsValue() {
        return pointsValue;
    }

    /** @return display name */
    public String getName() {
        return name;
    }

    /** @return current health */
    public int getCurrentHealth() {
        return currentHealth;
    }

    /** @return starting health */
    public int getMaxHealth() {
        return maxHealth;
    }
}
