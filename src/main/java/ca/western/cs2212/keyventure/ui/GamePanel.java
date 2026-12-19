/**
 * Author: Yanet (gameplay GUI); Vidhi Kothawala (class skeleton and character appearance integration).
 * AI assistance: ChatGPT generated the equipped-skin rendering connection.
 *  Description: This class represents the main game panel where the gameplay takes place.
 *  It includes the battle area, typing area, and game statistics
 *
 */



package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import ca.western.cs2212.keyventure.App;
import ca.western.cs2212.keyventure.game.PowerUpType;




// displays the gameplay interface, and connects the player's actions to the gameplay using Mainframe.

public class GamePanel extends JPanel {

    private final Color purple = new Color(100, 61, 143);
    private final Color lavender = new Color(244, 236, 255);
    private final Color yellow = new Color(255, 220, 98);

    private JLabel levelLabel;
    private JLabel healthLabel;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private JLabel progressLabel;
    private JLabel wordLabel;
    private JLabel speedLabel;
    private JLabel accuracyLabel;

    private JProgressBar opponentHealth;
    private JTextField typingField;

    private JButton attack;
    private JButton health;
    private JButton extraTime;

    private JPanel battle;
    private JPanel bottom;

    private Timer animation;

    private Timer gameplayTimer;

    private int currentLevel = 1;
    private int movement = 0;
    private int direction = 1;

    private String targetWord = "";
    private String characterSkin = "default";

    /**
     * Updates the cosmetic skin used in the battle area.
     * AI assistance: ChatGPT generated this method.
     * @param skin equipped character identifier
     */
    public void setCharacterSkin(String skin) {
        characterSkin = skin == null ? "default" : skin;
        repaint();
    }


    // Creates the gameplay screen with the battle area, typing area, and game statistics.
    // Chat GPT helpped with background, broder, and layout configuration

    public GamePanel() {

        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(224, 244, 255));
        setBorder(new EmptyBorder(20, 25, 20, 25));


        // Top section
        JPanel top = new JPanel(new BorderLayout());

        levelLabel = createLabel("Level 1", 24);

        JButton pause = new RoundedButton("PAUSE", lavender);

        JButton exit = new RoundedButton("EXIT",
            new Color(255, 223, 235));

        pause.addActionListener(e -> pauseGame());
        exit.addActionListener(e -> goBack());

        JPanel topButtons = new JPanel();

        topButtons.add(pause);
        topButtons.add(exit);

        top.add(levelLabel, BorderLayout.CENTER);
        top.add(topButtons, BorderLayout.EAST);

        // Game statistics
        JPanel stats = new JPanel(new GridLayout(2, 3, 5, 5));
        stats.setBackground(lavender);

        healthLabel = createLabel("Health: --", 16);
        timerLabel = createLabel("Time: --", 16);
        scoreLabel = createLabel("Points: --", 16);
        highScoreLabel = createLabel("High Score: --", 16);
        progressLabel = createLabel("Progress: --", 16);

        stats.add(healthLabel);
        stats.add(timerLabel);
        stats.add(scoreLabel);
        stats.add(highScoreLabel);
        stats.add(progressLabel);

        top.add(stats, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // Battle area


        battle = new JPanel() {

            // draws the battle area with the player and opponent characters, as well as the background based on the current level.

            // AI assitance: ChatGPT helped with the graphics and background for the battle area.

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawBattle(g);

            }
        };

        opponentHealth = new JProgressBar(0, 100);
        opponentHealth.setStringPainted(true);
        opponentHealth.setString("Opponent Health: --");
        opponentHealth.setForeground(new Color(85, 170, 110));

        JPanel battleArea = new JPanel(new BorderLayout());

        battleArea.add(battle, BorderLayout.CENTER);
        battleArea.add(opponentHealth, BorderLayout.SOUTH);

        add(battleArea, BorderLayout.CENTER);

        // Opponent animation

        // I made two timers.
        // Timer 1 is the animation timer that runs 25ms and targets 40FPS (written as NFR 23)
        // second timer is for the gameplay which runs 100ms
        //AI: Used Chat GPT for correct numbers for the intervals

        animation = new Timer(25, e -> {   movement += direction;

    if (movement >= 32 || movement <= 0) {
        direction = -direction;
    }
    battle.repaint();
});



    // Update the gameplay countdown


    gameplayTimer = new Timer(100, e -> {

    Window window = SwingUtilities.getWindowAncestor(this);

    if (window instanceof MainFrame) {
        MainFrame frame = (MainFrame) window;
        frame.updateGameTime();
    }
});

        // Typing area
        bottom = new JPanel(new GridLayout(5, 1, 0, 8));
        bottom.setOpaque(false);

        bottom.add(createLabel("Type this word!", 16));

        wordLabel = createLabel("Waiting for game...", 28);
        bottom.add(wordLabel);

        JPanel input = new JPanel(new BorderLayout());

        typingField = new JTextField();
        typingField.setFont(new Font("SansSerif", Font.PLAIN, 20));

       attack = new RoundedButton("ATTACK", yellow);

        // Connect the attack button to the gameplay session
        attack.addActionListener(e -> {

            Window window = SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                MainFrame frame = (MainFrame) window;
                frame.submitAttack();
            }
        });

        input.add(typingField, BorderLayout.CENTER);
        input.add(attack, BorderLayout.EAST);

        bottom.add(input);

        // Power-ups and retry
        JPanel powerUps = new JPanel(new GridLayout(1, 2, 10, 0));

        health = new RoundedButton("HEALTH POWER-UP",
            new Color(255, 223, 235));

        extraTime = new RoundedButton("EXTRA TIME", yellow);



        health.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                MainFrame frame = (MainFrame) window;
                frame.usePowerUp(PowerUpType.HEALTH);
            }
        });

        extraTime.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                MainFrame frame = (MainFrame) window;
                frame.usePowerUp(PowerUpType.EXTRA_TIME);
            }
        });


        powerUps.add(health);
        powerUps.add(extraTime);

        bottom.add(powerUps);

        // Typing statistics
        JPanel typingStats = new JPanel(new GridLayout(1, 2));

        speedLabel = createLabel("WPM: --", 15);
        accuracyLabel = createLabel("Accuracy: --", 15);

        typingStats.add(speedLabel);
        typingStats.add(accuracyLabel);

        bottom.add(typingStats);

        add(bottom, BorderLayout.SOUTH);

        // Update the word colours when the player types
        typingField.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
public void insertUpdate(DocumentEvent e) {
    highlightWord();
    App.getAudioManager().playTypingSound();
}


                @Override
                public void removeUpdate(DocumentEvent e) {
                    highlightWord();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    highlightWord();
                }
            }
        );

        typingField.addActionListener(e -> attack.doClick());

        resetGameView();
    }

/**
 * This draws the background player and oppononent using shapes
 *  background will change depending on the current level
 * g is the graphics used to draw the battle area
 * AI: Used Chat GPT to help me find the colours I wanted for the shapes and the backgrounds
 */

    private void drawBattle(Graphics g) {

        int w = battle.getWidth();
        int h = battle.getHeight();

        // Level 1: Forest
        if (currentLevel == 1) {

            g.setColor(new Color(215, 242, 255));
            g.fillRect(0, 0, w, h);

            for (int x = 30; x < w; x += 120) {

                g.setColor(new Color(140, 100, 65));
                g.fillRect(x, h - 100, 15, 70);

                g.setColor(new Color(85, 170, 110));
                g.fillOval(x - 20, h - 140, 55, 60);
            }

            g.setColor(new Color(129, 201, 149));

        // Level 2: Desert
        } else if (currentLevel == 2) {

            g.setColor(new Color(255, 235, 189));
            g.fillRect(0, 0, w, h);

            g.setColor(new Color(237, 195, 128));
            g.fillOval(0, h - 120, w / 2, 160);
            g.fillOval(w / 2, h - 140, w / 2, 180);

            g.setColor(new Color(216, 163, 94));

        // Level 3: Ice Kingdom
        } else {

            g.setColor(new Color(220, 229, 255));
            g.fillRect(0, 0, w, h);

            g.setColor(new Color(160, 185, 220));

            int[] x = {0, w / 2, w};
            int[] y = {h, 20, h};

            g.fillPolygon(x, y, 3);

            g.setColor(Color.WHITE);
        }

        // Ground and running path
        g.fillRect(0, h - 40, w, 40);

        g.setColor(new Color(210, 195, 160));
        g.fillRect(0, h - 40, w, 15);

        int playerX = w / 4;
        int enemyX = w * 3 / 4;
        int y = Math.max(0, h - 130);

        // AI assistance: ChatGPT generated this shared character rendering call.
        CharacterAppearance.draw(g, characterSkin, playerX, y);

        // Opponent
        g.setColor(new Color(180, 140, 220));

        g.fillRoundRect(enemyX - 35, y + movement / 4,
            70, 80, 25, 25);

        // Opponent eyes
        g.setColor(Color.BLACK);

        g.fillOval(enemyX - 17,
            y + movement / 4 + 20, 10, 12);

        g.fillOval(enemyX + 7,
            y + movement / 4 + 20, 10, 12);

        // Character names
        g.setColor(purple);

        g.drawString(CharacterAppearance.name(characterSkin), playerX - 25, h - 15);
        g.drawString("Opponent", enemyX - 30, h - 15);
    }

 /**
  * compares the typed letters of the player to the target word
  * the letters that are correct are green and the ones that aren't are red
  * the letters that have not been typed yet are purple
  * Due to NFR24, I created a way where users don't have to depend on colour
  */


    private void highlightWord() {

        if (targetWord.isEmpty()) {
            wordLabel.setText("Waiting for game...");
            return;
        }

        String typed = typingField.getText();
        String text = "<html>";

        for (int i = 0; i < targetWord.length(); i++) {

            String colour = "#643d8f";
            String startingStyle = "";
            String endingStyle = "";

//The correct letters will be italisized, incorrect will be underlined and not typed stays the same.


            if (i < typed.length()) {

                if (typed.charAt(i) == targetWord.charAt(i)) {
                    colour = "green";
                    startingStyle = "<i>";  //Used ChatGPT to understand how i can distinguish between the starting and ending styles
                    endingStyle = "</i>";
                } else {
                    colour = "red";
                   startingStyle = "<u>";
                    endingStyle = "</u>";

                }
            }


            // prevents any special characters from being treated as HTML
            String letter = String.valueOf(targetWord.charAt(i));

            letter = letter.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace(" ", "&nbsp;");

            text += "<font color='" + colour + "'>"
               + startingStyle  + letter + endingStyle  + "</font>";
        }

        wordLabel.setText(text + "</html>");
    }

/**
 * Recieves the next word from the gameplay logic implemented by Team 5 members
 *   Displays the word on the screen and clears the last input
 * word is the next word the player needs to type
 */


    public void setTargetWord(String word) {

        targetWord = word == null ? "" : word;

        typingField.setText("");
        highlightWord();
    }

    // returns the text entered by the player

    public String getTypedWord() {
        return typingField.getText();
    }


    // updates current level, name, and background
    public void setLevel(int level) {

        if (level < 1 || level > 3) {
            return;
        }

        currentLevel = level;

        String[] names = {
            "Forest", "Desert", "Ice Kingdom"
        };

        levelLabel.setText("Level " + level
            + " - " + names[level - 1]);

        battle.repaint();
    }


// hearts is the remaining health of the player
// time is the remaining time (seconds)

    public void updateGameStats(int hearts, double time,
            int score, int highScore) {

        String heartText = "";

        for (int i = 0; i < hearts; i++) {
            heartText += "♥ ";
        }

        if (hearts == 0) {
            heartText = "0";
        }

        healthLabel.setText("Health: " + heartText);
        healthLabel.setForeground(Color.RED);

        timerLabel.setText("Time: "
            + (int) Math.ceil(time) + "s");

        scoreLabel.setText("Points: " + score);
        highScoreLabel.setText("High Score: " + highScore);
    }


    // Shows how many opponents have been defeated

    public void updateProgress(int defeated, int total) {

        progressLabel.setText("Progress: "
            + defeated + "/" + total);
    }

/**
 *  updates opponent's health bar and text
 * current is the remaining health
 *  maximum is the maximum health it can have
 */
    public void updateOpponentHealth(int current, int maximum) {

        opponentHealth.setMaximum(Math.max(1, maximum));
        opponentHealth.setValue(current);

        opponentHealth.setString("Opponent Health: "
            + current + "/" + maximum);
    }

    // updates speed and accuracy

    public void updateTypingStats(double wpm, double accuracy) {

        speedLabel.setText("WPM: " + Math.round(wpm));

        accuracyLabel.setText("Accuracy: "
            + Math.round(accuracy) + "%");
    }


    // will enable or disable the gameplay controls depending on if the power-ups are avaiable
    // playing is if the player is able to play
    // healthAvailable is ig the health power up they clicked is available
    // timeavailable is if the extra time power up they chose is available
    public void setGameControls(boolean playing,
            boolean healthAvailable, boolean timeAvailable) {

        typingField.setEnabled(playing);
        attack.setEnabled(playing);

        health.setEnabled(playing && healthAvailable);
        extraTime.setEnabled(playing && timeAvailable);
    }


    // This shows/hides the typing challenge as well as the health of the opponent
    // also focusus the typing field when challenge is avaiable

    public void showChallenge(boolean visible) {

        bottom.setVisible(visible);
        opponentHealth.setVisible(visible);

        revalidate();
        repaint();

        if (visible && typingField.isEnabled()) {
            typingField.requestFocusInWindow();
        }
    }


    // this will reset the gameplay display, stats, position, and controls
    public void resetGameView() {

        setTargetWord("");

        healthLabel.setText("Health: --");
        healthLabel.setForeground(purple);

        timerLabel.setText("Time: --");
        scoreLabel.setText("Points: --");
        highScoreLabel.setText("High Score: --");
        progressLabel.setText("Progress: --");
        speedLabel.setText("WPM: --");
        accuracyLabel.setText("Accuracy: --");

        opponentHealth.setMaximum(100);
        opponentHealth.setValue(0);
        opponentHealth.setString("Opponent Health: --");

        movement = 0;
        direction = 1;

        setGameControls(false, false, false);
        showChallenge(false);
    }



/* starts the timer

*/

    public void startAnimation() {

        animation.start();
        gameplayTimer.start();

        if (typingField.isEnabled()) {
            typingField.requestFocusInWindow();
        }

    }

    /*

        // made sure that the timer stops when the game is paused and resumes when the game is resumed.
*/

    public void stopAnimation() {
        animation.stop();
        gameplayTimer.stop();
    }

/*
 pauses the game and displays a dialog with options to resume, restart, access sound settings, or exit the game.
*/


    private void pauseGame() {

    stopAnimation();

    Window window = SwingUtilities.getWindowAncestor(this);

    if (!(window instanceof MainFrame)) {
        return;
    }

    MainFrame frame = (MainFrame) window;

    frame.pauseSession();

    String[] options = {
        "Resume Game",
        "Restart Level",
        "Sound Settings",
        "End Game"
    };

    int choice = JOptionPane.showOptionDialog(
        this,
        "Game Paused",
        "Pause Menu",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.PLAIN_MESSAGE,
        null,
        options,
        options[0]
    );


    // different actions based on the player's choice in the pause menu
    if (choice == 1) {
        frame.startGame(currentLevel);

    } else if (choice == 2) {
        frame.showPage("Settings");

    } else if (choice == 3) {
    frame.exitGame();

    } else {
        frame.resumeSession();
        startAnimation();
    }
}


/*Creates a JLabel with the specified text and font size, and sets its color to purple.
 */


    private JLabel createLabel(String text, int size) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(purple);

        return label;
    }


    /*
    Stops animation and exists game through MainFrame

    */

  private void goBack() {

    stopAnimation();

    Window window = SwingUtilities.getWindowAncestor(this);

    if (window instanceof MainFrame) {
        ((MainFrame) window).exitGame();
    }
}

}