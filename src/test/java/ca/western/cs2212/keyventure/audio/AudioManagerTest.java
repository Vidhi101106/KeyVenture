package ca.western.cs2212.keyventure.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests the audio settings in AudioManager.
 *  AI assistance: ChatGPT helped write/verify small parts of the test methods.
 * @author Zainab
 */
class AudioManagerTest {

    /** Tests the default volume. */
    @Test
    void testDefaultVolume() {
        AudioManager audio = new AudioManager();
        assertEquals(0.5, audio.getVolume());
    }

    /** Tests changing the volume. */
    @Test
    void testChangeVolume() {
        AudioManager audio = new AudioManager();
        audio.setVolume(0.7);
        assertEquals(0.7, audio.getVolume());
    }

    /** Tests muting the audio. */
    @Test
    void testMute() {
        AudioManager audio = new AudioManager();
        audio.setMuted(true);
        assertTrue(audio.isMuted());
    }

    /** Tests unmuting the audio. */
    @Test
    void testUnmute() {
        AudioManager audio = new AudioManager();
        audio.setMuted(true);
        audio.setMuted(false);
        assertFalse(audio.isMuted());
    }

    /** Tests that an invalid volume throws an exception. */
    @Test
    void testInvalidVolume() {
        AudioManager audio = new AudioManager();
        assertThrows(IllegalArgumentException.class,
                () -> audio.setVolume(2.0));
    }

    /** Tests turning background music off. */
    @Test
    void testMusicOff() {
        AudioManager audio = new AudioManager();
        audio.setMusicEnabled(false);
        assertFalse(audio.isMusicEnabled());
    }

    /** Tests the default sound effects volume. */
    @Test
    void testDefaultSoundEffectsVolume() {
        AudioManager audio = new AudioManager();
        assertEquals(0.75, audio.getSoundEffectsVolume());
    }

    /** Tests changing the sound effects volume. */
    @Test
    void testChangeSoundEffectsVolume() {
        AudioManager audio = new AudioManager();
        audio.setSoundEffectsVolume(0.3);
        assertEquals(0.3, audio.getSoundEffectsVolume());
    }
}