/*
 * HealthPowerUp.java
 * Purpose: power-up that protects the current word so a miss costs no heart (Use Cases 4, 10).
 * Author: Jiya (Team 5, CS2212 Fall 2026); class skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

/**
 * Protects the player's hearts on the current word: if the player misses it, no heart
 * is lost. The protection only covers the word it was used on.
 */
public class HealthPowerUp implements PowerUp {

    /** Creates a Health power-up. */
    public HealthPowerUp() {
    }

    /**
     * Returns {@link PowerUpType#HEALTH}.
     */
    @Override
    public PowerUpType getType() {
        return PowerUpType.HEALTH;
    }

    /**
     * Returns true while a word is active, its time hasn't run out, and it isn't already protected.
     */
    @Override
    public boolean canActivate(GameSession session) {
        if (session == null) {
            return false;
        }
        TypingChallenge challenge = session.getCurrentChallenge();
        return challenge != null && !challenge.isExpired() && !session.isHeartProtected();
    }

    /**
     * Protects the current word from heart loss.
     */
    @Override
    public void activate(GameSession session) {
        if (!canActivate(session)) {
            throw new IllegalStateException("Health power-up can only be used once on an active word.");
        }
        session.activateHeartProtection();
    }
}
