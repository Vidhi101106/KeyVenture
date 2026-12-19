package ca.western.cs2212.keyventure.audio;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Handles music, sound effects and volume settings.
 * AI assistance: ChatGPT helped implement some parts of audio playback,
 * volume control, loading audio files and music settings.
 * @author Zainab
 */
public class AudioManager {

    private boolean muted;
    private double volume;
    private boolean musicEnabled;
    private double soundEffectsVolume;

    private Clip backgroundMusic;
    private Clip typingSound;
    private Clip damageSound;

    /** Creates an audio manager with default settings. */
    public AudioManager() {
        muted = false;
        volume = 0.5;
        musicEnabled = true;
        soundEffectsVolume = 0.75;
    }

    /** Plays background music on a loop. */
    public void playBackgroundMusic() {
        if (!musicEnabled || muted || volume == 0) {
            return;
        }

        if (backgroundMusic == null) {
            backgroundMusic = loadClip("background.wav");
        }

        if (backgroundMusic != null) {
            applyVolume(backgroundMusic);

            if (!backgroundMusic.isRunning()) {
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    /** Plays a sound when the player types correctly. */
    public void playTypingSound() {
        if (muted || volume == 0 || soundEffectsVolume == 0) {
            return;
        }

        if (typingSound == null) {
            typingSound = loadClip("typing.wav");
        }

        playSound(typingSound);
    }

    /** Plays a sound when the player takes damage. */
    public void playDamageSound() {
        if (muted || volume == 0 || soundEffectsVolume == 0) {
            return;
        }

        if (damageSound == null) {
            damageSound = loadClip("damage.wav");
        }

        playSound(damageSound);
    }

    /**
     * Changes the mute setting.
     * @param muted the new mute setting
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
        updateAudio();
    }

    /**
     * Checks if the game is muted.
     * @return true if muted
     */
    public boolean isMuted() {
        return muted;
    }

    /**
     * Changes the overall volume.
     * @param volume the new volume between 0 and 1
     * @throws IllegalArgumentException if the volume is invalid
     */
    public void setVolume(double volume) {
        if (!Double.isFinite(volume)
                || volume < 0 || volume > 1) {
            throw new IllegalArgumentException(
                    "Volume must be between 0 and 1.");
        }

        this.volume = volume;
        updateAudio();
    }

    /**
     * Gets the overall volume.
     * @return the current volume
     */
    public double getVolume() {
        return volume;
    }

    /**
     * Checks if background music is enabled.
     * @return true if music is enabled
     */
    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    /**
     * Gets the sound effects volume.
     * @return the current sound effects volume
     */
    public double getSoundEffectsVolume() {
        return soundEffectsVolume;
    }

    /**
     * Turns background music on or off.
     * @param enabled the new music setting
     */
    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;

        if (musicEnabled) {
            if (backgroundMusic == null) {
                backgroundMusic = loadClip("background.wav");
            }

            playBackgroundMusic();
        } else {
            stopBackgroundMusic();
        }
    }

    /**
     * Changes the sound effects volume.
     * @param soundEffectsVolume the new volume between 0 and 1
     * @throws IllegalArgumentException if the volume is invalid
     */
    public void setSoundEffectsVolume(double soundEffectsVolume) {
        if (!Double.isFinite(soundEffectsVolume)
                || soundEffectsVolume < 0
                || soundEffectsVolume > 1) {
            throw new IllegalArgumentException(
                    "Volume must be between 0 and 1.");
        }

        this.soundEffectsVolume = soundEffectsVolume;
        updateAudio();
    }

    /** Stops and closes the background music clip. */
    public void stopBackgroundMusic() {
        closeClip(backgroundMusic);
        backgroundMusic = null;
    }

    /** Stops all sounds and releases audio resources. */
    public void stopAllSounds() {
        stopBackgroundMusic();

        closeClip(typingSound);
        typingSound = null;

        closeClip(damageSound);
        damageSound = null;
    }

    /**
     * Stops an audio clip and releases its resources.
     * @param clip the audio clip to close
     */
    private void closeClip(Clip clip) {
        if (clip != null && clip.isOpen()) {
            clip.stop();
            clip.flush();
            clip.close();
        }
    }

    /**
     * Loads an audio file from the resources folder.
     * @param fileName the audio file name
     * @return the audio clip, or null if loading fails
     */
    private Clip loadClip(String fileName) {
        URL file = getClass().getResource(
                "/assets/audio/" + fileName);

        if (file == null) {
            System.err.println("Audio file not found: " + fileName);
            return null;
        }

        Clip clip = null;

        try (AudioInputStream stream =
                     AudioSystem.getAudioInputStream(file)) {

            clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;

        } catch (Exception e) {
            if (clip != null) {
                clip.close();
            }

            System.err.println("Could not load audio: " + fileName);
            return null;
        }
    }

    /**
     * Plays a sound from the beginning.
     * @param clip the sound to play
     */
    private void playSound(Clip clip) {
        if (clip == null || muted || volume == 0
                || soundEffectsVolume == 0) {
            return;
        }

        // Restart the sound from the beginning
        clip.stop();
        clip.setFramePosition(0);
        applyVolume(clip);
        clip.start();
    }

    /**
     * Sets the volume of an audio clip.
     * @param clip the audio clip
     */
    private void applyVolume(Clip clip) {
        if (clip == null) {
            return;
        }

        double currentVolume = volume;

        // Sound effects have a separate volume setting
        if (clip == typingSound || clip == damageSound) {
            currentVolume = volume * soundEffectsVolume;
        }

        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl control = (FloatControl)
                    clip.getControl(FloatControl.Type.MASTER_GAIN);

            float gain;

            if (muted || currentVolume == 0) {
                gain = control.getMinimum();
            } else {
                gain = (float) (20 * Math.log10(currentVolume));
            }

            // Keep the gain within the supported range
            gain = Math.max(control.getMinimum(),
                    Math.min(control.getMaximum(), gain));

            control.setValue(gain);
        }
    }

    /** Updates audio when the settings change. */
    private void updateAudio() {
        applyVolume(backgroundMusic);
        applyVolume(typingSound);
        applyVolume(damageSound);

        // Update background music
        if (backgroundMusic != null) {
            if (muted || volume == 0 || !musicEnabled) {
                backgroundMusic.stop();
            } else if (!backgroundMusic.isRunning()) {
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }

        // Stop sound effects if muted or the volume is zero
        if (muted || volume == 0 || soundEffectsVolume == 0) {
            if (typingSound != null) {
                typingSound.stop();
            }

            if (damageSound != null) {
                damageSound.stop();
            }
        }
    }
}