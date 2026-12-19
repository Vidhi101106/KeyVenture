
package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ca.western.cs2212.keyventure.game.GameResult;

/**
 * Displays the outcome and typing statistics of a level attempt.
 *
 * @author Team 5
 * @author Vidhi Kothawala (original results panel, badge notifications and navigation updates)
 * AI assistance: ChatGPT provided initial panel code and helped implement results
 */
public final class ResultPanel extends JPanel {

    private final JLabel heading = new JLabel("", SwingConstants.CENTER);
    private final JPanel statistics = new JPanel(new GridLayout(0, 2, 15, 10));
    private final JLabel saveStatus = new JLabel("", SwingConstants.CENTER);
    private final JButton continueButton;
    private final JButton retryButton;
    private final JButton nextLevelButton;
    private final JButton mainMenuButton;
    private boolean nextLevelAvailable;
    private final JButton retrySave = new JButton("Retry Save");

    /**
     * Creates the result screen with navigation callbacks.
     *
     * @param onContinue action for returning to the player screen
     * @param onRetry action for restarting the level
     * @param onNextLevel action for starting the next unlocked level
     * @param onMainMenu action for returning to the main menu
     * @param onRetrySave action for retrying a failed save
     */
    public ResultPanel(Runnable onContinue, Runnable onRetry,
                       Runnable onNextLevel, Runnable onMainMenu, Runnable onRetrySave) {

        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        add(heading, BorderLayout.NORTH);

        statistics.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 85, 155), 2),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        add(statistics, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 0, 10, 0));
        continueButton = createButton("Continue", new Color(200, 240, 230), onContinue);
        retryButton = createButton("Retry", new Color(255, 230, 153), onRetry);
        nextLevelButton = createButton("Next Level", new Color(200, 240, 230), onNextLevel);
        mainMenuButton = createButton("Main Menu", new Color(230, 220, 250), onMainMenu);
        buttons.add(continueButton);
        buttons.add(retryButton);
        buttons.add(nextLevelButton);
        buttons.add(mainMenuButton);

        retrySave.addActionListener(event -> onRetrySave.run());
        retrySave.setVisible(false);

        JPanel footer = new JPanel(new BorderLayout(10, 10));
        footer.add(saveStatus, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.CENTER);
        footer.add(retrySave, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Updates the screen with the latest attempt and player statistics.
     *
     * @param result completed attempt statistics
     * @param outcome completed, failed or voluntarily ended
     * @param personalHighScore player's personal best score
     * @param highestUnlockedLevel highest available level
     * @param activePlaySeconds active gameplay duration
     */
    public void showResult(GameResult result, String outcome,
                           int personalHighScore,
                           int highestUnlockedLevel,
                           double activePlaySeconds) {

        Objects.requireNonNull(result, "Result cannot be null");

        heading.setText(outcome);
        statistics.removeAll();

        addStatistic("Level", String.valueOf(result.levelNumber()));
        addStatistic("Attempt Score", String.valueOf(result.points()));
        addStatistic("Personal High Score",
                String.valueOf(personalHighScore));

        addStatistic("Average WPM", result.elapsedSeconds() > 0
                ? format(result.wordsPerMinute()) : "N/A");

        addStatistic("Peak WPM", result.elapsedSeconds() > 0
                ? format(result.peakWPM()) : "N/A");

        addStatistic("Accuracy", result.totalCharacters() > 0
                ? format(result.accuracyPercent()) + "%" : "N/A");

        addStatistic("Errors", String.valueOf(result.errorCount()));
        addStatistic("Correct Words", String.valueOf(result.correctWords()));

        addStatistic("Active Play Time",
                format(activePlaySeconds) + " seconds");

        addStatistic("Highest Unlocked Level",
                String.valueOf(highestUnlockedLevel));

        nextLevelAvailable = result.completed() && result.levelNumber() < 3
                && highestUnlockedLevel > result.levelNumber();
        nextLevelButton.setVisible(nextLevelAvailable);
        saveStatus.setText("Save status pending");
        retrySave.setVisible(false);

        revalidate();
        repaint();
    }

    /**
     * Displays the outcome of saving the player's progress.
     *
     * @param saved whether the save succeeded
     */
    public void setSaveStatus(boolean saved) {
        saveStatus.setText(saved
                ? "Progress saved successfully!"
                : "Unable to save progress. Please retry.");

        saveStatus.setForeground(saved
                ? new Color(30, 120, 60)
                : new Color(180, 40, 40));

        retrySave.setVisible(!saved);
        continueButton.setEnabled(saved);
        retryButton.setEnabled(saved);
        nextLevelButton.setEnabled(saved && nextLevelAvailable);
        mainMenuButton.setEnabled(saved);
    }

    /**
    * Displays notifications for badges earned during this attempt.
    *
    * @param badges newly earned badge names
    */
    public void showNewBadges(List<String> badges) {
        for (String badge : badges) {
            addStatistic("New Badge Unlocked!", badge);
        }

        revalidate();
        repaint();
    }

    private void addStatistic(String label, String value) {
        statistics.add(new JLabel(label));

        JLabel valueLabel = new JLabel(value, SwingConstants.RIGHT);
        valueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        statistics.add(valueLabel);
    }

    private JButton createButton(String text, Color color, Runnable action) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setOpaque(true);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        button.addActionListener(event -> action.run());
        return button;
    }

    private String format(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
