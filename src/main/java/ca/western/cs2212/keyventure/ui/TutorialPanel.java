package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

// AI assistance: helped structure a clean Swing TutorialPanel with scrollable instructions and back navigation.
/**
 * Tutorial view displayed from the main screen explaining KeyVenture gameplay,
 * controls, health, power-ups, pausing, settings, and progression.
 */
public class TutorialPanel extends JPanel {

    private final JButton backButton;

    public TutorialPanel(Runnable onBackToMenu) {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        setBackground(new Color(220, 235, 250)); //Changed the background colour to make it sync with the rest of the game.

        JLabel titleLabel = new JLabel("How to Play KeyVenture", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(new Color(80, 50, 130)); // Changed the title colour
        add(titleLabel, BorderLayout.NORTH);

        JTextArea tutorialText = new JTextArea(
                "1. OBJECTIVE\n"
                + "   Type the displayed words accurately and quickly to defeat your opponent\n"
                + "   and advance through all 3 levels.\n\n"
                + "2. CONTROLS\n"
                + "   • Type the active word shown on screen using your keyboard.\n"
                + "   • Press Backspace to fix mistakes before completing a word.\n"
                + "   • Complete words cleanly to build streaks and deal bonus progress.\n\n"
                + "3. SCORING & STATS\n"
                + "   • Speed (WPM), Accuracy (%), and Score are recorded at the end of each run.\n"
                + "   • Earn points to unlock and equip new cosmetic skins in your profile.\n\n"
                + "4. PROGRESSION\n"
                + "   • Complete Level 1 to unlock Level 2, and Level 2 to unlock Level 3.\n"
                + "   • Replay any unlocked level anytime to beat your personal best!\n\n"
                + "5. HEALTH & TIMER\n"
                + "   • You start each level with 3 hearts.\n"
                + "   • Incorrect submissions or running out of time can cause you to lose a heart.\n"
                + "   • Keep an eye on the timer while typing.\n"
                + "   • If you lose all your hearts, you will need to retry the level to complete it.\n\n"
                + "6. POWER-UPS\n"
                + "   • Health: Protect yourself from losing a heart.\n"
                + "   • Extra Time: Gives you more time to complete the current word.\n"
                + "   • Power-ups are limited, so use them wisely!\n\n"
                + "7. PAUSING THE GAME\n"
                + "   • Use the pause menu whenever you need a break.\n"
                + "   • You can resume your game, restart the level, change sound settings, or end your game.\n\n"
                + "8. SETTINGS & SAVING PROGRESS\n"
                + "   • Visit Settings to adjust background music and sound effects.\n"
                + "   • Enable Large Text to make the game easier to read.\n"
                + "   • Your progress is saved to your player account after a round.\n"
                + "   • Log back into your account to continue your adventure."
        );
        tutorialText.setEditable(false);
        tutorialText.setLineWrap(true);
        tutorialText.setWrapStyleWord(true);
        tutorialText.setFont(new Font("SansSerif", Font.PLAIN, 15));


        tutorialText.setForeground
        (Color.BLACK); // Changed the text colour to black to make it more readable against the background


        tutorialText.setBackground(Color.WHITE); // Chnaged the background colour of the tutorial text to make it more readable against the background.
        tutorialText.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JScrollPane scrollPane = new JScrollPane(tutorialText);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(70, 82, 105)));
        add(scrollPane, BorderLayout.CENTER);



        // changed the back button to have a rounded button look like the rest of the game
 backButton = new RoundedButton( "Back to Main Menu",
    new Color(230, 220, 250)
);

backButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
backButton.setPreferredSize(new Dimension(280, 45));

      backButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
backButton.setPreferredSize(new Dimension(280, 45));

backButton.addActionListener(e -> {
    if (onBackToMenu != null) {
        onBackToMenu.run();
    }
});

JPanel footer = new JPanel();
footer.setOpaque(false);
footer.add(backButton);
add(footer, BorderLayout.SOUTH);
    }




    public JButton getBackButton() {
        return backButton;
    }
}