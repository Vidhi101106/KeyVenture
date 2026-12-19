/**
 * This is the main application window for KeyVenture.
 * Provides the main menu and navigation between the different screens using CardLayout.
 * @author Yanet and Team 5's other members
 * @author Vidhi Kothawala (starter window, integration, badge notification and character shop wiring)
 * AI assistance: ChatGPT helped implement screen navigation and results integration.
 */


package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;

import ca.western.cs2212.keyventure.App;
import ca.western.cs2212.keyventure.account.AccountManager;
import ca.western.cs2212.keyventure.account.Player;
import ca.western.cs2212.keyventure.account.PlayerSettings;
import ca.western.cs2212.keyventure.account.Supervisor;
import ca.western.cs2212.keyventure.data.JsonDataStore;
import ca.western.cs2212.keyventure.game.GameResult;
import ca.western.cs2212.keyventure.game.GameSession;
import ca.western.cs2212.keyventure.game.StatisticsManager;
import ca.western.cs2212.keyventure.game.LevelCatalog;
import ca.western.cs2212.keyventure.game.Opponent;
import ca.western.cs2212.keyventure.game.PowerUpType;
import ca.western.cs2212.keyventure.game.TypingChallenge;


public final class MainFrame extends JFrame {

    // CardLayout lets the application switch between screens

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);


    private final AccountManager accountManager;

// Local storage for player accounts and supervisor credentials.
// I moved it outside of createaccount so that both the account manager and supervisor can access it.

private final JsonDataStore store = new JsonDataStore(Path.of("data"));

    // Used for the parent and teacher controls.
private final Supervisor supervisor;
private SupervisorPanel supervisorPanel;


private String settingsBackPage = "Main Menu";
private SettingsPanel settingsPanel;
private Player settingsOwner;
private PlayerSettings guestSettings = PlayerSettings.defaults();

    private PlayerProfilePanel playerProfilePanel;
    private CharacterShopPanel characterShopPanel;

    private LevelSelectPanel levelSelectPanel;

    private GamePanel gamePanel;

private HighScoresPanel highScoresPanel;

private ResultPanel resultPanel;

private GameSession gameSession;

private double activePlaySeconds = 0;



     //Creates the KeyVenture application window

    public MainFrame() {
        super("KeyVenture Team 5");

        accountManager = createAccountManager();

// Connect the supervisor to the account manager
supervisor = new Supervisor(accountManager, () -> {
    for (Player player : accountManager.listPlayers()) {
        player.setHighScore(0);
    }

    accountManager.persistPlayers();
});


 // Load the saved supervisor credentials when the application starts
 // Used ChatGPT to understand how to implement this correctly when loading the supervisor credentials from the JSON file.
 // I also used it to understand how to handle the IOException that may occur when loading the credentials.


try {
    supervisor.loadCredentials(store);
} catch (IOException e) {
    throw new UncheckedIOException(e);
}
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720, 480));

        createPages();
        setContentPane(content);
       // showPage("Player"); // Temporary for my testing

     //   showPage("Level Select"); // Temporary for my tests


     showPage("Main Menu"); // Start at the main menu (my default)


        setSize(900, 650);
        setLocationRelativeTo(null);
    }


    //Creates the main menu and registers the other screens.
     // Used ChatGPT strictly for formatting the main menu with correct dimensions and spacing between the buttons and the welcome message.

    /** Creates and registers the screens. */
    private void createPages() {

        // This will be the main menu, which is displayed first.

        JPanel menu = new JPanel(new BorderLayout(0, 18));


        // Light blue background to match the other screens.
        Color blue = new Color(220, 235, 250);
        menu.setBackground(blue);


        // This will be the logo at the top of the main menu.

        JLabel title = new JLabel(
            "KEY VENTURE",
            SwingConstants.CENTER
        );

        //Setting the font size to 18 for now, but can change it later if needed.
        title.setFont(
            new Font(Font.SANS_SERIF, Font.BOLD, 26)
        );

        title.setForeground(new Color(80, 50, 130));

        // Add a rounded border for the title to make it look like the prototype. Can adjust padding values
        title.setBorder(
            BorderFactory.createCompoundBorder(
                new RoundedBorder(),
                BorderFactory.createEmptyBorder(8, 20, 8, 20) // testing different padding values to see what looks best
            )
        );

        // Add a purple background color to the title.
        JPanel logoPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 20, 10)
        );

        logoPanel.add(title);
        menu.add(logoPanel, BorderLayout.NORTH);


        // This will be my welcome message and the main menu buttons.

        JPanel welcomePanel = new JPanel(
            new GridLayout(2, 1, 0, 10)
        );

        JLabel heading = new JLabel(
            "Choose your adventure!",
            SwingConstants.CENTER
        );



        heading.setFont(
            new Font(Font.SANS_SERIF, Font.BOLD, 34)
        );

        heading.setForeground(new Color(80, 50, 130));


        JLabel subtitle = new JLabel(
            "Type words, defeat opponents, and collect rewards!",
            SwingConstants.CENTER
        );

        subtitle.setFont(
            new Font(Font.SANS_SERIF, Font.PLAIN, 18)
        );

        welcomePanel.add(heading);
        welcomePanel.add(subtitle);



         // This will be the main menu buttons,
         //which are divided into three sections: the main PLAY / LOG IN button, four secondary buttons, and the EXIT button.
         // Keeps the button rows evenly sized when resizing the window




        JPanel controls = new JPanel(
            new GridLayout(4, 1, 0, 15)
        );

        // Main PLAY / LOG IN button.
        JPanel playRow = new JPanel(
            new GridLayout(1, 1)
        );

        addNavigationButton(
            playRow,
            "PLAY / LOG IN",
            "Login"
        );



        // This was developed to make the main screen fit-the-screen.

        controls.add(playRow);

                // The 4 other buttons.
            JPanel options = new JPanel(
            new GridLayout(1, 2, 25, 0)
        );

        JPanel secondRow = new JPanel(
            new GridLayout(1, 2, 25, 0)
        );

        secondRow.setOpaque(false);



        addNavigationButton(
            options,
            "HIGH SCORES",
            "High Scores"
        );

        addNavigationButton(
            options,
            "HOW TO PLAY",
            "Tutorial"
        );

        addNavigationButton(
            secondRow,
            "SETTINGS",
            "Settings"
        );

        addNavigationButton(
            secondRow,
            "PARENT/TEACHER",
            "Supervisor Controls"
        );

controls.add(options); controls.add(secondRow);

        //the exit button and its colour
        JButton exit = new RoundedButton(
            "EXIT",
            new Color(195, 230, 255)
        );

        // Wanted to make the exit button text larger
        exit.setFont(
            new Font(Font.SANS_SERIF, Font.BOLD, 18)
        );

        exit.addActionListener(event -> dispose());

        // This is to make the exit button look taller.

        controls.add(exit);




//  This is to keep the buttons from stretching across the window.
 //had to experiment with different values to find the best one.
 //  but we can change it later if we want to.

            controls.setPreferredSize(
            new Dimension(650, 280)
        );


        // Keeps the welcome message and buttons together
        JPanel centeredControls = new JPanel(
            new BorderLayout(0, 20)
        );

        centeredControls.add(welcomePanel, BorderLayout.NORTH);
        centeredControls.add(controls, BorderLayout.CENTER);

        //Main Menu Border layout
           // Used ChatGPT to help center the main menu when resizing the window.
        //Used it debug the layout (specifically the spacing between the buttons and the welcome message) and to make the main menu look more visually appealing.

JPanel mainContent = new JPanel(
    new GridBagLayout()
);

mainContent.add(centeredControls);


        mainContent.setBorder(
            BorderFactory.createCompoundBorder(
                new RoundedBorder(),
                BorderFactory.createEmptyBorder(
                    20, 20, 20, 20
                )
            )
        );

        JPanel outerPanel = new JPanel(
            new BorderLayout()
        );

        outerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                10, 35, 10, 35
            )
        );

        outerPanel.add(
            mainContent,
            BorderLayout.CENTER
        );

        menu.add(
            outerPanel,
            BorderLayout.CENTER
        );


        // Used ChatGPT to help me understand how to make the background of the main menu can show through all the panels ( setOpaque(false)
        logoPanel.setOpaque(false);
        welcomePanel.setOpaque(false);
        controls.setOpaque(false);
        playRow.setOpaque(false);
        options.setOpaque(false);
        centeredControls.setOpaque(false);
        mainContent.setOpaque(false);
        outerPanel.setOpaque(false);


        // The little message at the bottom of the main menu, which credits my team and also the course

        JLabel footer = new JLabel(
            "<html><center>"
            + "This was developed by Yanet, Jiya, Vidhi, Zainab, and Vaishnarvee"
            + "<br>CS2212 at Western University, Fall 2026, Team 5"
            + "</center></html>",
            SwingConstants.CENTER
        );




        //This section is where I fetch the code from my teammates and add it to my main menu:

        menu.add(footer, BorderLayout.SOUTH);

        // Register the Main Menu.
        content.add(menu, "Main Menu");

        // Register the LOGIN SCREEN

        // This displays the actual LoginPanel rather than that temporary placeholder.
        LoginPanel loginPanel = new LoginPanel();

        content.add(loginPanel, "Login");

                // Register the real Create Account screen.
        CreateAccountPanel createAccountPanel = new CreateAccountPanel();
        content.add(createAccountPanel, "Create Account");

        // Register the player profile screen.
        playerProfilePanel = new PlayerProfilePanel();


        content.add(playerProfilePanel, "Player");

        characterShopPanel = new CharacterShopPanel(
                accountManager::persistPlayers,
                () -> openPlayerProfile(accountManager.getCurrentPlayer()));
        content.add(characterShopPanel, "Character Shop");

        // Register the level select screen.

        levelSelectPanel = new LevelSelectPanel();
        content.add(levelSelectPanel, "Level Select");

        gamePanel = new GamePanel();
        content.add(gamePanel, "Gameplay");


        // Register the high scores screen.

        highScoresPanel =
            new HighScoresPanel(() -> showPage("Main Menu"));

        content.add(highScoresPanel, "High Scores");


        // Register the settings screen.
        settingsPanel =
            new SettingsPanel(App.getAudioManager(), () -> {
                if (settingsBackPage.equals("Gameplay")) {
                    resumeSession();
                }

                showPage(settingsBackPage);
            }, this::savePlayerSettings);


        content.add(settingsPanel, "Settings");


        // Register the result screen.
        resultPanel = new ResultPanel(
            () -> openPlayerProfile(accountManager.getCurrentPlayer()),
            () -> startGame(gameSession.getLevel().getLevelNumber()),
            () -> startGame(gameSession.getLevel().getLevelNumber() + 1),
            this::logoutPlayer,
            () -> saveProgress()
        );

        content.add(resultPanel, "Result");

        // Register the parent and teacher controls screen.
        supervisorPanel = new SupervisorPanel(
            createSupervisorBackend(),
            () -> showPage("Main Menu")
        );
        content.add(supervisorPanel, "Supervisor Controls");


        // Register the tutorial screen and connect it back to the main menu.
        TutorialPanel tutorialPanel = new TutorialPanel(
            () -> showPage("Main Menu")
        );
        content.add(tutorialPanel, "Tutorial");

    }



// Temporary player for testing the profile screen:
    //    Player testPlayer = new Player("Explorer");
     //   playerProfilePanel.updateProfile(testPlayer);



     // Creates a nice pastel navigation button.
     //  Used ChatGpt to help me with the right numbers to get the colours I wanted using RGB values

    private void addNavigationButton(
        JPanel panel,
        String label,
        String target
    ) {
        Color color = new Color(230, 220, 250);

        if (label.equals("PLAY / LOG IN")) {
            color = new Color(255, 230, 160); //wanted a light yellow colour for the play button

        } else if (label.equals("HIGH SCORES")) {
            color = new Color(250, 213, 223); // wanted a light pink colour for the high scores

        } else if (label.equals("HOW TO PLAY")) {
            color = new Color(200, 240, 230); // wanteed a light green colour for how to play

        } else if (label.equals("SETTINGS")) {
            color = new Color(230, 220, 250);

        } else if (label.equals("PARENT/TEACHER")) {
            color = new Color(255, 218, 185); // wanted a light orange colour for the parent/teacher button
        }

        JButton button = new RoundedButton( // rounded button is another java class I created to make the buttons look more like the prototype.
            label,
            color
        );

        button.setFont(
    new Font(Font.SANS_SERIF, Font.BOLD, 18)
);

        button.addActionListener(
            event -> showPage(target)
        );

        panel.add(button);
    }


      //Draws the rounded purple border used on the main menu.

    private static class RoundedBorder
        extends AbstractBorder {

        @Override
        public void paintBorder(
            Component component,
            Graphics graphics,
            int x,int y,
            int width, int height
        ) {

            // Graphics 2d is used to draw the border with anti-aliasing for smoother edges.
            Graphics2D g2 =
                (Graphics2D) graphics.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(
                new Color(150, 85, 155)
            );

            g2.drawRoundRect(
                x,y, width - 1, height - 1,
                35, 35
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(
            Component component
        ) {
            return new Insets(2, 2, 2, 2);
        }
    }

     // Displays the requested screen.
      //pageName the name of the screen to show

    /** Shows the requested screen.
     * @param pageName screen name
     */
    public void showPage(String pageName) {
        Player current = accountManager.getCurrentPlayer();
        if (current != settingsOwner) {
            settingsOwner = current;
            settingsPanel.applySettings(current == null ? guestSettings : current.getSettings());
        }

        if (pageName.equals("Player")) {
            Player player = accountManager.getCurrentPlayer();
            if (player == null) {
                showPage("Login");
                return;
            }
            playerProfilePanel.updateProfile(player);
            levelSelectPanel.updateLevels(player);
        }

        if (pageName.equals("Character Shop")) {
            Player player = accountManager.getCurrentPlayer();
            if (player == null) {
                showPage("Login");
                return;
            }
            characterShopPanel.open(player);
        }

        if (pageName.equals("High Scores")) {

            highScoresPanel.refreshScores(() ->  accountManager.listPlayers().stream()  .map(player -> new HighScoresPanel.ScoreEntry(
                        player.getUsername(),  player.getHighScore())).toList()
            );
        }

        // Makes sure the settings screen knows where to go back to when the user presses the back button.
    if (pageName.equals("Settings")) {
    settingsPanel.refreshSettings();
    settingsBackPage = playerProfilePanel.isVisible() ? "Player" : "Main Menu";

    if (gamePanel.isVisible() && gameSession != null
            && gameSession.isActive()
            && gameSession.isPaused()) {
        settingsBackPage = "Gameplay";
    }
}

// Start a fresh supervisor login whenever the screen is opened.
if (pageName.equals("Supervisor Controls")) {
    supervisorPanel.open();
}
    cards.show(content, pageName);
    if (settingsPanel.isLargeText()) {
        settingsPanel.applyTextSize();
    }

// Moves keyboard focus to the newly opened screen for accessibility.
// AI assistance: ChatGPT helped with debugging my keyboard focus navigation.
// Orginally, it would only work with the main menu but i added this to ensure it works with all the pages.


SwingUtilities.invokeLater(() -> {
    for (Component component : content.getComponents()) {
        if (component.isVisible()) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .focusNextComponent(component);
            break;
        }
    }
});


    if (gamePanel != null) {

        if (pageName.equals("Gameplay")) {
            gamePanel.startAnimation();
        } else {
            gamePanel.stopAnimation();
        }
    }

}
/**
 * Connects the supervisor screen to the account manager
    * This allows the supervisor to perform administrative actions
 * methods to the existing account and supervisor classes.
 * @return the supervisor backend connection
 */


private SupervisorPanel.Backend createSupervisorBackend() {

    return new SupervisorPanel.Backend() {


        /**
         * This will allow the supervisor to set up a password if one has not been configured yet.
         * Used supervisor.isConfigured() to check if the supervisor password has already been set up.
         *  If it has, then the supervisor cannot set up a new password. Methods are in supervisorpanel.java
         */

@Override
public boolean isConfigured() {
    return supervisor.isConfigured();
}

@Override
public void configurePassword(char[] password) {

    if (supervisor.isConfigured()) {
        throw new IllegalStateException(
            "Supervisor password already exists"
        );
    }

    try {
        supervisor.configureAndSavePassword(password, store);

    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}


        @Override
        public boolean authenticate(char[] password) {
            return supervisor.authenticate(password);
        }

        @Override
        public boolean isAuthenticated() {
            return supervisor.isAuthenticated();
        }

        @Override
        public void logout() {
            supervisor.logout();
        }

        @Override
        public List<String> listUsernames() {
            checkAuthorization();

            return accountManager.listPlayers().stream()
                .map(Player::getUsername)
                .toList();
        }

        /** Returns the selected player’s progress. */
        @Override
        public String getProgress(String username) {
            checkAuthorization();

            for (Player player : accountManager.listPlayers()) {
                if (player.getUsername().equals(username)) {
                    StatisticsManager stats = new StatisticsManager(player.getSessionHistory());
                    return "Username: " + player.getUsername()
                        + "\nHighest Unlocked Level: " + player.getHighestUnlockedLevel()
                        + "\nHigh Score: " + player.getHighScore()
                        + "\nTotal Sessions: " + player.getTotalSessions()
                        + "\nCorrect Words: " + player.getTotalCorrectWords()
                        + "\nAverage WPM: " + String.format("%.2f", stats.getAverageWPM())
                        + "\nPeak WPM: " + String.format("%.2f", stats.getPeakWPM())
                        + "\nAccuracy: " + String.format("%.2f", stats.getAccuracy()) + "%"
                        + "\nErrors: " + stats.getTotalErrors()
                        + "\nTime Played: " + String.format("%.1f", stats.getTotalTimePlayed()) + " seconds"
                        + "\nHighest Level Reached: " + stats.getHighestLevelReached();
                }
            }

            throw new IllegalArgumentException("Player not found");
        }

        @Override
        public void createAccount(String username, char[] password) {
            checkAuthorization();
            accountManager.createAccount(username, password);
            accountManager.logout();
        }

        @Override
        public void resetPassword(String username, char[] password) {
            supervisor.resetPlayerPassword(username, password);
        }


// Using the method in Supervisor panel to reset the typing statistics of a player without removing their progress.
// This is useful for parents or teachers who want to give their students a fresh start without losing their achievements in the game.


@Override
public void resetTypingStatistics(String username) {
    // Reset typing statistics without removing the player's progress.
    checkAuthorization();

    supervisor.resetPlayerTypingStatistics(
        username,
        accountManager,
        accountManager::persistPlayers
    );
}

        @Override
        public void resetHighScores() {
            supervisor.resetHighScores();
        }

        private void checkAuthorization() {
            if (!supervisor.isAuthenticated()) {
                throw new SecurityException("Supervisor authorization required");
            }
        }
    };
}


// Creates the account manager and connects it to the local storage.
private AccountManager createAccountManager() {
    return new AccountManager(new AccountManager.PlayerStorage() {

        @Override
        public List<Player> loadPlayers() {
            try {
                return store.loadPlayers();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        @Override
        public void savePlayers(List<Player> players) {
            try {
                store.savePlayers(players);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    });
}

/** Saves preferences for the active player without changing other accounts.
 * AI assistance: ChatGPT helped implement settings persistence (Vidhi).
 * @param settings selected sound and text preferences
 */
private void savePlayerSettings(PlayerSettings settings) {
    Player player = accountManager.getCurrentPlayer();
    if (player == null) {
        guestSettings = settings;
        return;
    }
    PlayerSettings previous = player.getSettings();
    player.setSettings(settings);
    try {
        accountManager.persistPlayers();
    } catch (RuntimeException e) {
        player.setSettings(previous);
        throw e;
    }
}

// Returns the account manager for the application.
public AccountManager getAccountManager() {
    return accountManager;
}

/**
 * Opens the current player's profile.
 * @param player player to display
 */
public void openPlayerProfile(Player player) {
    showPage("Player");
}

/**
 * Saves and clears the current player before returning to the main menu.
 */
public void logoutPlayer() {
    try {
        accountManager.logout();
        gameSession = null;
        showPage("Main Menu");
    } catch (RuntimeException e) {
        JOptionPane.showMessageDialog(this, "Unable to save progress. Please retry logout.",
                "Save Error", JOptionPane.ERROR_MESSAGE);
    }
}


/**
 * Starts a new game session for the specified level.
*/


public void startGame(int level) {

    Player player = accountManager.getCurrentPlayer();

    if (player == null) {
        showPage("Login");
        return;
    }

    if (level < 1 || level > 3
            || level > player.getHighestUnlockedLevel()) {
        return;
    }

    gamePanel.resetGameView();
activePlaySeconds = 0;


    gamePanel.setLevel(level);
    gamePanel.setCharacterSkin(player.getEquippedSkin());

    LevelCatalog catalog = new LevelCatalog();
    gameSession = new GameSession(player, catalog.getLevel(level));
    gameSession.start();

    gamePanel.setTargetWord(
        gameSession.getCurrentChallenge().getTargetWord()
    );

    refreshGameView();
    gamePanel.showChallenge(true);
    showPage("Gameplay");


    /**
     *  my Temporary values for testing the GUI.
   // gamePanel.showChallenge(true);
   // gamePanel.setTargetWord("adventure");
    //gamePanel.updateGameStats(3, 30, 80, player.getHighScore());
    //gamePanel.updateProgress(2, 4);
    //gamePanel.updateOpponentHealth(3, 4);

    //gamePanel.updateTypingStats(45, 90);
    //gamePanel.setGameControls(true, false, false);

    //showPage("Gameplay");

    */
}

// Updates the game view with the current game session data.

private void refreshGameView() {
    if (gameSession == null) {
        return;
    }

    TypingChallenge challenge = gameSession.getCurrentChallenge();
    Opponent opponent = gameSession.getCurrentOpponent();
    double time = 0;

    if (challenge != null) {
        time = challenge.getRemainingSeconds();
    }

    gamePanel.updateGameStats(
        gameSession.getRemainingHearts(),
        time,
        gameSession.getEarnedPoints(),
        gameSession.getPlayer().getHighScore()
    );

    gamePanel.updateProgress(
        gameSession.getDefeatedOpponentCount(),
        gameSession.getLevel().getOpponents().size()
    );

    if (opponent != null) {
        gamePanel.updateOpponentHealth(
            opponent.getCurrentHealth(),
            opponent.getMaxHealth()
        );
    }

    gamePanel.updateTypingStats(
        gameSession.getTypingTracker().calculateWPM(),
        gameSession.getTypingTracker().calculateAccuracy()
    );

    gamePanel.setGameControls(
        gameSession.isActive() && !gameSession.isPaused(),
        gameSession.getPowerUpCount(PowerUpType.HEALTH) > 0,
        gameSession.getPowerUpCount(PowerUpType.EXTRA_TIME) > 0
    );
}

public void submitAttack() {
    if (gameSession == null || !gameSession.isActive()
            || gameSession.isPaused()) {
        return;
    }



    String input = gamePanel.getTypedWord();
    if (input.isBlank()) {
        return;
    }

    double elapsed = gameSession.getCurrentChallenge().getElapsedSeconds();


    boolean correct = gameSession.submitWord(input, elapsed);

    if (correct) {
        App.getAudioManager().playDamageSound();
}

if (gameSession.isOver()) {
    finishGame(false);
    return;
}


    if (gameSession.getCurrentChallenge() != null) {
        gamePanel.setTargetWord(
            gameSession.getCurrentChallenge().getTargetWord()
        );
    }

    refreshGameView();
}

/**
 *
 *  Updates the game time and checks for timeouts or game over conditions.
 */
public void updateGameTime() {

    if (gameSession == null || !gameSession.isActive()
            || gameSession.isPaused()) {
        return;
    }

activePlaySeconds += 0.1;
boolean timedOut = gameSession.tick(0.1);


    if (gameSession.isOver()) {
    finishGame(false);
    return;
}

    if (timedOut && gameSession.getCurrentChallenge() != null) {
        gamePanel.setTargetWord(
            gameSession.getCurrentChallenge().getTargetWord()
        );
    }

    refreshGameView();
}

/**
 *  Activates a power-up for the current game session.
 */


public void usePowerUp(PowerUpType type) {

    if (gameSession == null || !gameSession.isActive()
            || gameSession.isPaused()) {
        return;
    }

    gameSession.activatePowerUp(type);

    refreshGameView();
}

/**
 *  Pauses the current game session.
*/


public void pauseSession() {

    if (gameSession != null && gameSession.isActive()
            && !gameSession.isPaused()) {
        gameSession.pause();
    }
}

/**
 * resumes the current game session.
*/


public void resumeSession() {

    if (gameSession != null && gameSession.isActive()
            && gameSession.isPaused()) {
        gameSession.resume();
        refreshGameView();
    }
}

/** Displays the results when a level ends. AI assistance: result integration.
 * @param exited whether the player ended the attempt early
 */
private void finishGame(boolean exited) {


    GameResult result = gameSession.getResult();
    Player player = gameSession.getPlayer();

    gamePanel.stopAnimation();

    String outcome;

if (exited) {
    outcome = "Game Ended";
} else if (result.completed()) {
    outcome = "Level Complete!";
} else {
    outcome = "Level Failed!";
}

    resultPanel.showResult(
        result,
        outcome,
        player.getHighScore(),
        player.getHighestUnlockedLevel(),
        activePlaySeconds
    );

    // Display only badges newly earned during this attempt.
    resultPanel.showNewBadges(gameSession.getNewlyEarnedBadges());

    saveProgress();
    showPage("Result");
}

// Saves the player's progress.
private void saveProgress() {
    try {
        accountManager.persistPlayers();
        resultPanel.setSaveStatus(true);
    } catch (RuntimeException e) {
        resultPanel.setSaveStatus(false);
    }
}
// Ends the current game and displays the results.
public void exitGame() {
    if (gameSession != null && gameSession.isActive()) {
        gameSession.failLevel();
        finishGame(true);
    } else {
        showPage("Player");
    }
}

}

