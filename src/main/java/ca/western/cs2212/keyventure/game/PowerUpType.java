/*
 * PowerUpType.java
 * Purpose: identifies the kinds of power-ups available during gameplay (Use Case 10).
 * Author: Jiya (Team 5, CS2212 Fall 2026); enum skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

/** Power-ups a player can use during a typing challenge (Use Case 10). */
public enum PowerUpType {
    /** Adds extra seconds to the current word's timer. */
    EXTRA_TIME,
    /** Protects the current word: missing it costs no heart. */
    HEALTH
}
