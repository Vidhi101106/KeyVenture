package ca.western.cs2212.keyventure.account;

/**
 * Stores a player's sound and accessibility preferences.
 * @author Vidhi (settings persistence integration)
 * AI assistance: ChatGPT provided the implementation.
 */
public record PlayerSettings(boolean musicEnabled, int soundEffectsPercent, boolean largeText) {
    /** Validates the saved sound effects percentage. */
    public PlayerSettings {
        if (soundEffectsPercent < 0 || soundEffectsPercent > 100) {
            throw new IllegalArgumentException("Sound effects volume must be between 0 and 100.");
        }
    }

    /** Returns the original game defaults. */
    public static PlayerSettings defaults() {
        return new PlayerSettings(true, 75, false);
    }
}
