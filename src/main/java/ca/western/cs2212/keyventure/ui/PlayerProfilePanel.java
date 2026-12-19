/**
 * Author: Yanet (original GUI); Vidhi Kothawala (badge/shop integration and profile fixes).
 * AI assistance: ChatGPT helped implement badge display.
 * Description: This class is responsible for displaying the player's profile information, such as username, unlocked level, high score, reward points, typing speed, and accuracy.
 * It also provides navigation buttons for starting a new game, selecting a level, accessing settings, and logging out.
 */

package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import ca.western.cs2212.keyventure.account.Player;
import ca.western.cs2212.keyventure.game.StatisticsManager;



public class PlayerProfilePanel extends JPanel {

    private final Color purple = new Color(100, 61, 143);
    private final Color lavender = new Color(244, 236, 255);
    private final Color yellow = new Color(255, 220, 98);

    private JLabel welcomeLabel;
    private JLabel levelLabel;
    private JLabel scoreLabel;
    private JLabel pointsLabel;
    private JLabel speedLabel;
    private JLabel accuracyLabel;

        private JPanel badgeNames;


         // // Available achievement badges.
    private final List<String> availableBadges = List.of(
        Player.STEADY_TYPIST, Player.SPEED_AND_PRECISION
    );



    // Creates the player profile panel with a heading, player statistics, badges, and navigation buttons.
 // Chat GPT assisted in creating the layout, specifically the numbers I need to make the grid layout look proportionate 
    /** Builds the profile screen. */
    public PlayerProfilePanel() {

        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(224, 244, 255));
        setBorder(new EmptyBorder(20, 35, 20, 35));

        // Heading
        JPanel heading = new JPanel(new GridLayout(2, 1));
        heading.setOpaque(false);

        welcomeLabel = createLabel("Hello, Explorer!", 28);

        heading.add(welcomeLabel);
        heading.add(createLabel("Look how far you've come!", 14));

        add(heading, BorderLayout.NORTH);

        // Player statistics
        JPanel stats = new JPanel(new GridLayout(6, 1, 0, 8));
        stats.setBackground(lavender);
        stats.setBorder(new EmptyBorder(15, 20, 15, 20));

        levelLabel = createLabel("Unlocked Level: --", 16);
        scoreLabel = createLabel("High Score: --", 16);
        pointsLabel = createLabel("Reward Points: --", 16);
        speedLabel = createLabel("Average WPM: -- | Peak WPM: --", 16);
        accuracyLabel = createLabel("Accuracy: --", 16);


        // Add a heading for the stats section with all the information about the player's progress that we needed to include 
        stats.add(createLabel("MY PROGRESS", 22));
        stats.add(levelLabel);
        stats.add(scoreLabel);
        stats.add(pointsLabel);
        stats.add(speedLabel);
        stats.add(accuracyLabel);

        // Badges
        JPanel badges = new JPanel(new GridLayout(2, 1, 0, 5));
        badges.setBackground(new Color(255, 245, 207));
        badges.setBorder(new EmptyBorder(10, 15, 10, 15));

        badges.add(createLabel("YOUR BADGES", 18));

        badgeNames = new JPanel(new GridLayout(1, 0, 5 , 5));
        badgeNames.setOpaque(false);


        // Currently hardcoded badge names, but can be updated to dynamically display badges based on the player's achievements in the future.
     //   badgeNames.add(createLabel("☆ First Quest", 13));
       // badgeNames.add(createLabel("☆ Speed Star", 13));
       // badgeNames.add(createLabel("☆ Word Hero", 13));


        // Displays the available badges.
        // No earned badges are displayed until the backend is connected.
      updateBadges(availableBadges, List.of());
    

        badges.add(badgeNames);

        JPanel middle = new JPanel(new BorderLayout(0, 15));
        middle.setOpaque(false);

        middle.add(stats, BorderLayout.CENTER);
        middle.add(badges, BorderLayout.SOUTH);

        add(middle, BorderLayout.CENTER);

        // Navigation buttons
        JPanel buttons = new JPanel(new GridLayout(0, 2, 10, 10));
        buttons.setOpaque(false);

        JButton newGame = new RoundedButton("NEW GAME", yellow);

        JButton selectLevel = new RoundedButton("SELECT LEVEL",
            new Color(202, 243, 225));

        JButton shop = new RoundedButton("CHOOSE CHARACTER", new Color(255, 235, 189));
        shop.addActionListener(e -> goToPage("Character Shop"));

        JButton settings = new RoundedButton("SETTINGS", lavender);

        JButton logout = new RoundedButton("LOG OUT",
            new Color(255, 223, 235));

        // Start a new game at level 1 through GameSession.


        newGame.addActionListener(e -> {

    Window window = SwingUtilities.getWindowAncestor(this);

    if (window instanceof MainFrame) {
        ((MainFrame) window).startGame(1);
    }
});


        selectLevel.addActionListener(e -> goToPage("Level Select"));

        settings.addActionListener(e -> goToPage("Settings"));


 // Log out and return to the main menu.
 
        logout.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof MainFrame frame) {
                frame.logoutPlayer();
            }
        });

        buttons.add(newGame);
        buttons.add(selectLevel);
        buttons.add(shop);
        buttons.add(settings);
        buttons.add(logout);

        add(buttons, BorderLayout.SOUTH);
    }


    /** Updates the player profile using the supplied player. AI assistance: statistics integration.
     * @param player current player
     */


    public void updateProfile(Player player) {

        if (player == null) {
            return;
        }

        welcomeLabel.setText("Hello, " + player.getUsername() + "!");

        levelLabel.setText("Unlocked Level: "  + player.getHighestUnlockedLevel());

        scoreLabel.setText("High Score: " + player.getHighScore());

        pointsLabel.setText("Reward Points: " + player.getPoints());

        
        StatisticsManager stats = new StatisticsManager(player.getSessionHistory());
        speedLabel.setText(String.format("Average WPM: %.2f | Peak WPM: %.2f",
                stats.getAverageWPM(), stats.getPeakWPM()));
        accuracyLabel.setText(String.format("Accuracy: %.2f%%", stats.getAccuracy()));

        // Display the saved badge ownership for this player.
        updateBadges(availableBadges, player.getEarnedBadges());
    }

    

  /**
     * Updates the badges displayed on the player's profile.
     * Earned and locked badges have different symbols, text, and colours.
     * @param availableBadges all available badge names
     * @param earnedBadges badge names earned by the player
     */

    public void updateBadges(List<String> availableBadges,
                             List<String> earnedBadges) {

        // Remove the old badges before displaying the updated ones.
        badgeNames.removeAll();

        // Go through each badge and check if the player has earned it.
        for (String badge : availableBadges) {

            JLabel badgeLabel = createLabel(badge, 13);

            if (earnedBadges.contains(badge)) {

                badgeLabel.setText("★ " + badge + " : Earned");
                badgeLabel.setForeground(new Color(140, 100, 0));

            } else {

                badgeLabel.setText("☆ " + badge + " : Locked");
                badgeLabel.setForeground(Color.DARK_GRAY);
            }

            if (badge.equals(Player.STEADY_TYPIST)) {
                badgeLabel.setToolTipText(
                    "Complete a level with at least 20 WPM and 90% accuracy."
                );
            } else if (badge.equals(Player.SPEED_AND_PRECISION)) {
                badgeLabel.setToolTipText(
                    "Complete a level with at least 40 WPM and 95% accuracy."
                );
            }

            if (badgeLabel.getToolTipText() != null) {
                badgeLabel.setText("<html><center>" + badgeLabel.getText()
                        + "<br>" + badgeLabel.getToolTipText() + "</center></html>");
            }
            badgeNames.add(badgeLabel);
        }

        // Refresh the badge section to display the changes.
        badgeNames.revalidate();
        badgeNames.repaint();
    }

    // Creates a JLabel with the specified text and font size, 
    // centered horizontally, and with a purple color

    private JLabel createLabel(String text, int size) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(purple);

        return label;
    }


    // Navigates to the specified page in the MainFrame by calling the showPage method.
    private void goToPage(String page) {

        Window window = SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage(page);
        }
    }
}