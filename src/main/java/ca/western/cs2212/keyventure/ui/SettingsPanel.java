package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import ca.western.cs2212.keyventure.audio.AudioManager;
import ca.western.cs2212.keyventure.account.PlayerSettings;


/**
 * Allows players to change sound and text settings.
 * AI assistance: ChatGPT helped implement some of the panel layout,
 * and some parts of the settings methods and event listeners.
 * @author Zainab
 */
public class SettingsPanel extends JPanel {

    private final AudioManager audioManager;
    private final Consumer<PlayerSettings> persistSettings;

    private JRadioButton musicOn;
    private JRadioButton musicOff;
    private JSlider soundSlider;
    private JLabel soundLabel;
    private JComboBox<String> textSize;

    private boolean largeText = false;

    // Stores the original font sizes
    private final Map<Component, Font> originalFonts = new WeakHashMap<>();

    /**
     * Creates the settings screen.
     * @param audioManager the game's audio manager
     * @param backAction returns to the previous page
     */
    public SettingsPanel(AudioManager audioManager, Runnable backAction) {
        this(audioManager, backAction, settings -> {});
    }

    /**
     * Creates the settings screen with a callback for saving player preferences.
     * AI assistance: ChatGPT helped integrate persistence (Vidhi).
     * @param audioManager shared audio manager
     * @param backAction returns to the previous page
     * @param persistSettings saves the selected preferences
     */
    public SettingsPanel(AudioManager audioManager, Runnable backAction,
                         Consumer<PlayerSettings> persistSettings) {
        this.audioManager = audioManager;
        this.persistSettings = persistSettings;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        Color purple = new Color(80, 50, 130); // switched to a darker purple colour for the settings panel, used ChatGPT to help me find the right RGB values for it.


        setBackground(new Color(220, 235, 250)); // changed the background colour to match the rest of the game

        // Heading
        JPanel header = new JPanel(new GridLayout(3, 1, 0 ,5)); // added 0 and 5 to the grid layout to make spacing between the heading and the rest of panel are even.
        header.setOpaque(false);

        JLabel logo = new JLabel("KEYVENTURE");
        logo.setForeground(purple);
        logo.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel title = new JLabel("Sound and Accessibility");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.BLACK);// changed the colour of the title to black to make it more readable and match the rest of the game

        JLabel description = new JLabel(
                "Adjust sound and text settings.");

                   description.setFont(new Font("SansSerif", Font.PLAIN, 16));
        description.setForeground(Color.BLACK);

        header.add(logo);
        header.add(title);
        header.add(description);

        add(header, BorderLayout.NORTH);

        // Settings controls
        JPanel controls = new JPanel(new GridLayout(3, 1, 15, 15));
        controls.setOpaque(false);

        // Background music
        JPanel musicPanel = new JPanel(new BorderLayout());

        // Changed the background music section to a light yellow colour
         musicPanel.setBackground(new Color(255, 230, 160));
        musicPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));


        musicOn = new JRadioButton("ON");
        musicOff = new JRadioButton("OFF");

     // Changed the font size and removed the grey background.
        musicOn.setFont(new Font("SansSerif", Font.BOLD, 16));
        musicOff.setFont(new Font("SansSerif", Font.BOLD, 16));


        musicOn.setForeground(Color.BLACK);
        musicOff.setForeground(Color.BLACK);

        musicOn.setOpaque(false);
        musicOff.setOpaque(false);


        ButtonGroup musicGroup = new ButtonGroup();
        musicGroup.add(musicOn);
        musicGroup.add(musicOff);

       // Added a panel to stop the radio buttons from stretching
        // when the game window is enlarged.


JPanel musicOptions = new JPanel(new GridBagLayout());

//made the panel transparent so that the background colour of the music section is visible
musicOptions.setOpaque(false);
musicOptions.add(musicOn);
musicOptions.add(musicOff);


// Added a label for the background music section to make it more clear what the radio buttons are for.
JLabel musicLabel = new JLabel("Background music");
musicLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
musicLabel.setForeground(Color.BLACK);

musicPanel.add(musicLabel, BorderLayout.WEST);
musicPanel.add(musicOptions, BorderLayout.EAST);

        // Sound effects volume
        JPanel soundPanel = new JPanel(new BorderLayout());


      // Changed the sound effects section to a light green colour.
        soundPanel.setBackground(new Color(200, 240, 230));
        soundPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        soundLabel = new JLabel("Sound effects: 75%");
        soundLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        soundLabel.setForeground(Color.BLACK);

        soundSlider = new JSlider(0, 100, 75);
        soundSlider.setMajorTickSpacing(25);
        soundSlider.setPaintTicks(true);
        soundSlider.setPaintLabels(true);

        // Changed the slider background to match its section.
        soundSlider.setOpaque(false);
        soundSlider.setForeground(Color.BLACK);

        soundSlider.addChangeListener(e ->
                soundLabel.setText("Sound effects: "
                        + soundSlider.getValue() + "%"));

        soundPanel.add(soundLabel, BorderLayout.NORTH);
        soundPanel.add(soundSlider, BorderLayout.CENTER);

        // Readable text options
         JPanel textPanel = new JPanel(new BorderLayout(10, 10));

        // Changed the readable text section to a light purple colour.
        textPanel.setBackground(new Color(230, 220, 250));
        textPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        String[] sizes = {"Standard", "Large"};
        textSize = new JComboBox<>(sizes);

        textSize.setFont(new Font("SansSerif", Font.PLAIN, 16));
        textSize.setForeground(Color.BLACK);
        textSize.setBackground(Color.WHITE);

        JLabel textLabel = new JLabel("Readable text");
        textLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        textLabel.setForeground(Color.BLACK);

        // Added a panel to stop the dropdown from stretching
        // when the game window is enlarged.
        JPanel textOptions = new JPanel(new GridBagLayout());
        textOptions.setOpaque(false);
        textOptions.add(textSize);

        textPanel.add(textLabel, BorderLayout.WEST);
        textPanel.add(textOptions, BorderLayout.EAST);

        controls.add(musicPanel);
        controls.add(soundPanel);
        controls.add(textPanel);

// Used ChatGPT to help keep the settings centred
        // instead of stretching across the entire window.
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;

        center.add(controls, constraints);

        add(center, BorderLayout.CENTER);



        // Save and Back buttons are updated to match the rest of the game.

JPanel buttons = new JPanel(new GridLayout(1, 2, 20, 0));
buttons.setOpaque(false);

// Changed the buttons to rounded buttons to match the rest of the game.
JButton saveButton = new RoundedButton(
        "Save", new Color(255, 230, 160));

JButton backButton = new RoundedButton(
        "Back", new Color(230, 220, 250));

saveButton.setFont(new Font("SansSerif", Font.BOLD, 18));
backButton.setFont(new Font("SansSerif", Font.BOLD, 18));

saveButton.setForeground(Color.BLACK);
backButton.setForeground(Color.BLACK);

saveButton.setPreferredSize(new Dimension(180, 45));
backButton.setPreferredSize(new Dimension(180, 45));

saveButton.addActionListener(e -> saveSettings());

backButton.addActionListener(e -> {
    refreshSettings();
    backAction.run();
});

buttons.add(saveButton);
buttons.add(backButton);

// Used ChatGPT to help keep the buttons centred when resizing the window.
JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
footer.setOpaque(false);
footer.add(buttons);

add(footer, BorderLayout.SOUTH);


        refreshSettings();
    }

    /** Applies the selected settings after successful persistence. */
    private void saveSettings() {
        PlayerSettings selected = new PlayerSettings(musicOn.isSelected(),
                soundSlider.getValue(), "Large".equals(textSize.getSelectedItem()));
        try {
            persistSettings.accept(selected);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Unable to save settings. Please retry.",
                    "Save Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        applySettings(selected);
        JOptionPane.showMessageDialog(this, "Settings applied!");
    }

    /** Restores saved preferences to both the controls and the application. */
    public void applySettings(PlayerSettings settings) {
        audioManager.setSoundEffectsVolume(settings.soundEffectsPercent() / 100.0);
        audioManager.setMusicEnabled(settings.musicEnabled());
        largeText = settings.largeText();
        refreshSettings();
        applyTextSize();
    }

    /** Applies the saved text size to the game window. */
    public void applyTextSize() {
        // Apply text size to the whole game window
        Window window = SwingUtilities.getWindowAncestor(this);

        if (window != null) {
            updateTextSize(window);
            window.revalidate();
            window.repaint();
        } else {
            updateTextSize(this);
            revalidate();
            repaint();
        }

    }

    /**
    * Changes the text size throughout the game.
    * @param component the component to update
    */
    private void updateTextSize(Component component) {
        if (component instanceof JLabel
                || component instanceof AbstractButton
                || component instanceof JComboBox<?>
                || component instanceof JTextField
                || component instanceof JTextArea
                || component instanceof JTable
                || component instanceof JList<?>) {

            Font originalFont = originalFonts.get(component);

            if (originalFont == null) {
                originalFont = component.getFont();

                if (originalFont != null) {
                    originalFonts.put(component, originalFont);
                }
            }

            if (originalFont != null) {
                float size = originalFont.getSize2D();

                // Increase the original font size by 25%
                if (largeText) {
                    size *= 1.25f;
                }

                component.setFont(originalFont.deriveFont(size));
            }
        }

        // Update components inside panels
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                updateTextSize(child);
            }
        }
    }

    /** Displays the current settings. */
    public void refreshSettings() {
        musicOn.setSelected(audioManager.isMusicEnabled());
        musicOff.setSelected(!audioManager.isMusicEnabled());

        int volume = (int) Math.round(
                audioManager.getSoundEffectsVolume() * 100);

        soundSlider.setValue(volume);
        soundLabel.setText("Sound effects: " + volume + "%");

        textSize.setSelectedItem(
                largeText ? "Large" : "Standard");
    }

    /**
     * Checks if large text is enabled.
     * @return true if large text is enabled
     */
    public boolean isLargeText() {
        return largeText;
    }

    /**
     * Gets the volume shown on the slider.
     * @return the volume percentage
     */
    public int getDisplayedVolume() {
        return soundSlider.getValue();
    }

    /**
     * Checks if music is selected.
     * @return true if the ON option is selected
     */
    public boolean isMusicSelected() {
        return musicOn.isSelected();
    }

    /**
     * Gets the selected text size.
     * @return the selected text size
     */
    public String getSelectedTextSize() {
        return (String) textSize.getSelectedItem();
    }
}