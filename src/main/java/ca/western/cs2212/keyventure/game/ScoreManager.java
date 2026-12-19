/*
 * ScoreManager.java
 * Purpose: calculates points for defeated opponents and levels (Use Case 5).
 * Author: Jiya ; class skeleton by Vidhi.
 * Code algorithm and structure planned by Jiya and Vidhi; AI (claude) implementation assisted with some code completion and refactoring.
 */
package ca.western.cs2212.keyventure.game;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Calculates points for defeated opponents. Each opponent is worth its own
 * {@link Opponent#getPointsValue()}, and a level's score is the sum over the opponents defeated in it (0 if none).
 */
public class ScoreManager {

    /** Creates a score manager. It has no state, so one instance can be reused. */
    public ScoreManager() {
    }

    /**
     * Returns the points for one defeated opponent.
     */
    public int calculateOpponentPoints(Opponent opponent) {
        if (opponent == null) {
            throw new IllegalArgumentException("Opponent must not be null.");
        }
        int points = opponent.getPointsValue();
        if (points < 0) {
            throw new IllegalArgumentException(
                    "Opponent '" + opponent.getName() + "' has a negative point value: " + points);
        }
        return points;
    }

    /**
     * Returns the total points for all opponents defeated in a level; duplicates count once.
     */
    public int calculateLevelPoints(List<Opponent> defeated) {
        if (defeated == null) {
            throw new IllegalArgumentException("Defeated opponent list must not be null.");
        }
        // Opponent doesn't override equals(), so track duplicates by object identity.
        Set<Opponent> alreadyCounted = Collections.newSetFromMap(new IdentityHashMap<>());
        int total = 0;
        for (Opponent opponent : defeated) {
            int points = calculateOpponentPoints(opponent);
            if (alreadyCounted.add(opponent)) {
                total = Math.addExact(total, points); // throws if the total overflows int
            }
        }
        return total;
    }
}
