package ca.western.cs2212.keyventure;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import ca.western.cs2212.keyventure.audio.AudioManager;

/**
 * Tests the shared audio manager and application shutdown.
 * AI assistance: ChatGPT helped verify small parts of the test methods.
 * @author Zainab
 */
class AppTest {

    /** Tests that the shared audio manager exists. */
    @Test
    void testAudioManagerExists() {
        assertNotNull(App.getAudioManager());
    }

    /** Tests that the same audio manager is returned. */
    @Test
    void testSharedAudioManager() {
        AudioManager first = App.getAudioManager();
        AudioManager second = App.getAudioManager();

        assertSame(first, second);
    }

    /** Tests that audio settings are shared. */
    @Test
    void testSharedAudioSettings() {
        AudioManager audio = App.getAudioManager();
        double originalVolume = audio.getSoundEffectsVolume();

        try {
            audio.setSoundEffectsVolume(0.4);

            assertEquals(0.4,
                    App.getAudioManager().getSoundEffectsVolume());
        } finally {
            audio.setSoundEffectsVolume(originalVolume);
        }
    }

    /** Tests that shutdown can be called more than once. */
    @Test
    void testShutdown() {
        assertDoesNotThrow(() -> {
            App.shutdown();
            App.shutdown();
        });
    }
}