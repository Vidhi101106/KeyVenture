/*
 * TypingTracker.java
 * Purpose: records each typing attempt and calculates WPM, accuracy and errors for a game session.
 * Author: Vidhi.
 * Implementation developed with ChatGPT assistance.
 */

package ca.western.cs2212.keyventure.game;

/*
 * Records typing attempts and calculates player performance
 * throughout a gameplay session.
 */

public class TypingTracker {

    private int correctCharacters;
    private int totalCharacters;
    private int errors;
    private double elapsedMinutes;
    private double peakWPM;
    private int correctWords;
    private int attempts;

    /** Creates an empty performance tracker. */
    public TypingTracker() {
    }

    /** Records an attempt without additional timing information. */
    public void recordInput(String expected, String actual) {
        recordInput(expected, actual, 0.0);
    }

    /**
     * Records one typing attempt and its duration in seconds.
     */
    public void recordInput(String expected, String actual,
                            double elapsedSeconds) {

        if (expected == null || actual == null) {
            throw new IllegalArgumentException(
                    "Typing input cannot be null");
        }

        if (!Double.isFinite(elapsedSeconds) || elapsedSeconds < 0) {
            throw new IllegalArgumentException(
                    "Elapsed time must be finite and non-negative");
        }

        int correctThisAttempt = 0;

        // Compare each typed character with the target character.
        for (int i = 0; i < actual.length(); i++) {
            if (i < expected.length()
                    && actual.charAt(i) == expected.charAt(i)) {
                correctThisAttempt++;
            }
        }

        // Accumulate statistics across all attempts.
        correctCharacters += correctThisAttempt;
        int charactersThisAttempt =
            Math.max(expected.length(), actual.length());
        
        totalCharacters += charactersThisAttempt;
        errors += charactersThisAttempt - correctThisAttempt;
        elapsedMinutes += elapsedSeconds / 60.0;
        attempts++;

        // Count correctly typed words, including words in phrases.
        String[] expectedWords = expected.strip().split("\\s+");
        String[] actualWords = actual.strip().split("\\s+");

        for (int i = 0;
             i < Math.min(expectedWords.length, actualWords.length);
             i++) {

            if (!expectedWords[i].isEmpty()
                    && expectedWords[i].equals(actualWords[i])) {
                correctWords++;
            }
        }

        // Update the highest typing speed recorded for an attempt.
        if (elapsedSeconds > 0) {
            double attemptWPM = (correctThisAttempt / 5.0)
                    / (elapsedSeconds / 60.0);

            peakWPM = Math.max(peakWPM, attemptWPM);
        }
    }

    /** Calculates the average typing speed for the session. */
    public double calculateWPM() {
        if (elapsedMinutes == 0) {
            return 0.0;
        }

        return (correctCharacters / 5.0) / elapsedMinutes;
    }

    /** Calculates the percentage of correctly typed characters. */
    public double calculateAccuracy() {
        if (totalCharacters == 0) {
            return 0.0;
        }

        return (double) correctCharacters / totalCharacters * 100.0;
    }

    /** Returns the accumulated typing error count. */
    public int getErrors() {
        return errors;
    }

    /** Returns the highest recorded attempt WPM. */
    public double getPeakWPM() {
        return peakWPM;
    }

    /** Returns the count of correctly typed words. */
    public int getCorrectWords() {
        return correctWords;
    }

    /** Returns the count of matching characters. */
    public int getCorrectCharacters() {
        return correctCharacters;
    }

    /** Returns the total character count used for accuracy. */
    public int getTotalCharacters() {
        return totalCharacters;
    }

    /** Returns the number of recorded attempts. */
    public int getAttempts() {
        return attempts;
    }

    /** Returns the elapsed typing time in seconds. */
    public double getElapsedSeconds() {
        return elapsedMinutes * 60.0;
    }

   
/** Generates the end-of-level performance summary. */
public GameResult createResult(int levelNumber, int points,
                               boolean completed) {

    return new GameResult(
            levelNumber,
            points,
            completed,
            calculateWPM(),
            calculateAccuracy(),
            errors,
            peakWPM,
            correctWords,
            getElapsedSeconds(),
            attempts,
            correctCharacters,
            totalCharacters
    );
}
}