package ca.western.cs2212.keyventure.ui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.SwingUtilities;

import ca.western.cs2212.keyventure.audio.AudioManager;

/**
 * Tests the settings panel.
 * AI assistance: ChatGPT helped write/verify small parts of the test methods.
 * @author Zainab
 */
class SettingsPanelTest {

    /** Tests creating the settings panel. */
    @Test
    void testCreatePanel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            assertNotNull(panel);
        });
    }

    /** Tests the default text size. */
    @Test
    void testDefaultTextSize() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            assertFalse(panel.isLargeText());
            assertEquals("Standard", panel.getSelectedTextSize());
        });
    }

    /** Tests that music is enabled by default. */
    @Test
    void testDefaultMusic() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            assertTrue(panel.isMusicSelected());
        });
    }

    /** Tests the default slider volume. */
    @Test
    void testDefaultVolume() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            assertEquals(75, panel.getDisplayedVolume());
        });
    }

    /** Tests that the panel keeps the existing volume. */
    @Test
    void testAudioSettings() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            audio.setSoundEffectsVolume(0.4);

            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            assertEquals(0.4, audio.getSoundEffectsVolume());
            assertEquals(40, panel.getDisplayedVolume());
        });
    }

    /** Tests refreshing the slider volume. */
    @Test
    void testRefreshVolume() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            audio.setSoundEffectsVolume(0.2);
            panel.refreshSettings();

            assertEquals(20, panel.getDisplayedVolume());
        });
    }

    /** Tests refreshing the music setting. */
    @Test
    void testRefreshMusic() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            audio.setMusicEnabled(false);
            panel.refreshSettings();

            assertFalse(panel.isMusicSelected());
        });
    }

    /** Tests the minimum and maximum slider values. */
    @Test
    void testVolumeLimits() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AudioManager audio = new AudioManager();
            SettingsPanel panel = new SettingsPanel(audio, () -> {});

            audio.setSoundEffectsVolume(0.0);
            panel.refreshSettings();
            assertEquals(0, panel.getDisplayedVolume());

            audio.setSoundEffectsVolume(1.0);
            panel.refreshSettings();
            assertEquals(100, panel.getDisplayedVolume());
        });
    }
}