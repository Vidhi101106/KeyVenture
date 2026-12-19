/*
 * Difficulty.java
 * Purpose: the difficulty tiers a level can have; each uses its own word list (Use Case 13).
 * Author:Jiya; maintained by Vidhi and Jiya
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

/** Difficulty tiers described in the gameplay UML. */
public enum Difficulty {
    /** Short, common lowercase words. */
    EASY,
    /** Longer lowercase words. */
    MEDIUM,
    /** Long words and phrases with capitals and punctuation. */
    HARD
}
