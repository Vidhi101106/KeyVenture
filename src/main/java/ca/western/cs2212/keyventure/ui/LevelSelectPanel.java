/**
 * Author: Yanet 
 * Description: This class is the level selection panel for the game. 
 * It allows players to select a level to play and displays the difficulty of each level. 
 * The panel also includes a back button to return to the player profile page.
 * Displays the level selection panel 
 * Shows the available levels and their difficulties, and allows players to select a level to play.
 */


package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import ca.western.cs2212.keyventure.account.Player;
import ca.western.cs2212.keyventure.game.Difficulty;




public class LevelSelectPanel extends JPanel {

    private final JButton[] levelButtons = new JButton[3];
    private int selectedLevel = 1;

    private final Color purple = new Color(100, 61, 143);
    private final Color yellow = new Color(255, 220, 98);


/**
 * This creates the level select panel with a heading, level selection buttons, and a back button
 * The level selection buttons are created using the createLevel method, which takes in the level
 * number, difficulty, and background color as parameters 
 * The back button takes the player back to the profile page.
 */
    
    public LevelSelectPanel() {


        //Used chat gpt to help with the dimensions of the level select panel and the spacing between the components.

        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(224, 244, 255));
        setBorder(new EmptyBorder(20, 35, 20, 35));

        // Heading
        JLabel heading = new JLabel("Select a Level", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 28));
        heading.setForeground(purple);

        add(heading, BorderLayout.NORTH);

        // Level selection
        JPanel levels = new JPanel(new GridLayout(3, 1, 0, 15));
        levels.setOpaque(false);

        levels.add(createLevel(1, Difficulty.EASY,
            new Color(202, 243, 225)));

        levels.add(createLevel(2, Difficulty.MEDIUM,
            new Color(244, 236, 255)));

        levels.add(createLevel(3, Difficulty.HARD,
            new Color(255, 223, 235)));

        add(levels, BorderLayout.CENTER);

        // the back button
        JButton back = new RoundedButton("BACK TO PROFILE",
            new Color(244, 236, 255));

        back.addActionListener(e -> goToPage("Player"));

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(back);

        add(bottom, BorderLayout.SOUTH);

        //The only level that is automatically unlocked is level 1 so that the player can start playing the game.
        // The other levels will be unlocked as the player progresses through the game and completes the previous levels.
        unlockLevels(1);
    }


    // This method creates a level selection button with the given level number, difficulty, and background color

    private JPanel createLevel(int number, Difficulty difficulty, Color colour) {

        JPanel row = new JPanel(new BorderLayout(20, 0));
        row.setBackground(colour);
        row.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel details = new JPanel(new GridLayout(2, 1));
        details.setOpaque(false);

        JLabel name = new JLabel("Level " + number);
        name.setFont(new Font("SansSerif", Font.BOLD, 22));
        name.setForeground(purple);

        JLabel difficultyLabel = new JLabel(difficulty.toString());
        difficultyLabel.setForeground(purple);

        details.add(name);
        details.add(difficultyLabel);

        JButton play = new RoundedButton("PLAY", yellow);
        play.setPreferredSize(new Dimension(130, 40));

/**
 * The level select panel will allow players to select a level to play. 
 *  When the player clicks on the play button, the game will start at the selected level.
 * The selected level will be stored in the selectedLevel variable, which can be accessed using the getSelectedLevel() method.
 */
        
            play.addActionListener(e -> {  selectedLevel = number;
            Window window = SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {

                ((MainFrame) window).startGame(number);
            }
        });

        // The level buttons are stored in an array so that they can be easily accessed and updated when the player unlocks new levels
                levelButtons[number - 1] = play; // the game levels start at 1, so subtract 1 to get the correct index in the array

                row.add(details, BorderLayout.CENTER);
                row.add(play, BorderLayout.EAST);

                return row;
            }


            // This method updates the level selection panel based on the player's progress in the game.

    public void updateLevels(Player player) {

        if (player != null) {
            unlockLevels(player.getHighestUnlockedLevel());
        }
    }

    /**
     * This method unlocks the levels based on the player's progress in the game
     * The levels are unlocked in order, so if the player has unlocked level 2, level 1 will also be unlocked
*/

    private void unlockLevels(int highestLevel) {

        for (int i = 0; i < levelButtons.length; i++) {

            if (i < highestLevel) {
                levelButtons[i].setEnabled(true);
                levelButtons[i].setText("PLAY");

            } else {

                levelButtons[i].setEnabled(false);
                levelButtons[i].setText("LOCKED");
            }
        }
    }

    // This method returns the selected level that the player has chosen to play

    public int getSelectedLevel() {
        return selectedLevel;
    }

    /**
     * This method navigates to the specified page in the main frame when the back button is clicked
     *  The page parameter is a string that represents the name of the page to navigate to
     */


    
    private void goToPage(String page) {

        Window window = SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage(page);
        }
    }
}