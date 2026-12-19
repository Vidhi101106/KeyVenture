/*
 * PowerUp.java
 * Purpose: the common contract for power-ups used during a typing challenge (Use Case 10).
 * Author: Jiya; interface skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

/**
 * A power-up that helps the player during the current typing challenge.
 *
 * Callers should check {@link #canActivate(GameSession)} first. If it returns false,
 * show an "unavailable" message and don't use up the power-up (Use Case 10).
 */
public interface PowerUp {

    /**
     * Returns which kind of power-up this is.
     */
    PowerUpType getType();

    /**
     * Returns true if the power-up can be used right now in this session.
     */
    boolean canActivate(GameSession session);

    /**
     * Applies the power-up's effect.
     *
     * @throws IllegalStateException if {@link #canActivate(GameSession)} is false
     */
    void activate(GameSession session);
}
