/*
 * ExtraTimePowerUp.java
 * Purpose: power-up that adds 5 seconds to the current word's timer (Use Case 10).
 * Author: Jiya (Team 5, CS2212 Fall 2026); class skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

/** Adds {@value #EXTRA_SECONDS} seconds to the current word's timer. */
public class ExtraTimePowerUp implements PowerUp {
    /** Seconds added each time this power-up is used. */
    public static final double EXTRA_SECONDS = 5;

    /** Creates an Extra Time power-up. */
    public ExtraTimePowerUp() {
    }

    /**
     * Returns {@link PowerUpType#EXTRA_TIME}.
     */
    @Override
    public PowerUpType getType() {
        return PowerUpType.EXTRA_TIME;
    }

    /**
     * Returns true while a word is on screen and its time hasn't run out.
     */
    @Override
    public boolean canActivate(GameSession session) {
        if (session == null) {
            return false;
        }
        TypingChallenge challenge = session.getCurrentChallenge();
        return challenge != null && !challenge.isExpired();
    }

    /**
     * Adds {@value #EXTRA_SECONDS} seconds to the current word.
     */
    @Override
    public void activate(GameSession session) {
        if (!canActivate(session)) {
            throw new IllegalStateException("Extra Time can only be used while a word is active.");
        }
        session.getCurrentChallenge().extendTimeLimit(EXTRA_SECONDS);
    }
}
