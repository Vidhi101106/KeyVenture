package ca.western.cs2212.keyventure;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import ca.western.cs2212.keyventure.audio.AudioManager;
import ca.western.cs2212.keyventure.ui.MainFrame;

/**
 * Starts and closes the KeyVenture game.
 * AI assistance: ChatGPT helped with some parts of implement startup,
 * shutdown, audio management and error handling.
 * @author Team 5
 * @author Zainab
 */

public final class App {

    // Shared audio manager for the game
    private static final AudioManager audioManager = new AudioManager();

    /** Prevents App objects from being created. */
    private App() {
    }

    /**
     * Starts the game.
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> startApplication());
    }

    /** Opens the main window and starts the music. */
    private static void startApplication() {
        MainFrame frame = null;

        try {
            frame = new MainFrame();

            // Stop audio when the game closes
            frame.addWindowListener(new WindowAdapter() {

                /**
                 * Handles the window closing.
                 * @param e window event
                 */
                @Override
                public void windowClosing(WindowEvent e) {
                    shutdown();
                }

                /**
                 * Handles the window being closed.
                 * @param e window event
                 */
                @Override
                public void windowClosed(WindowEvent e) {
                    shutdown();
                }
            });

            frame.setVisible(true);
            audioManager.playBackgroundMusic();

        } catch (RuntimeException e) {
            shutdown();

            if (frame != null) {
                frame.dispose();
            }

            // Show an error if the game fails to start
            System.err.println("Application startup failed: "
                    + e.getMessage());

            JOptionPane.showMessageDialog(
                    null,
                    "Unable to start KeyVenture.",
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Gets the shared audio manager.
     * @return the game's audio manager
     */
    public static AudioManager getAudioManager() {
        return audioManager;
    }

    /** Stops all sounds and releases audio resources. */
    public static void shutdown() {
        audioManager.stopAllSounds();
    }
}