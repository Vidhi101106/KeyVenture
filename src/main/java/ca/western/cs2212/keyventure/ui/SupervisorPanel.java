
package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;



/**
 * Provides password-protected parent and teacher controls.
 *
 * @author Team 5
 * @author Vidhi (original panel)
 * @author Yanet (GUI integration and layout)
 */
public final class SupervisorPanel extends JPanel {

    /**
     * Contract for connecting the supervisor interface
     * to account management and persistent storage.
     *
     * Protected operations must verify authorization.
     * Mutation methods must save successfully before returning,
     * or throw an exception if unsuccessful.
     */
    public interface Backend {
        boolean authenticate(char[] password);

        boolean isConfigured();
    void configurePassword(char[] password);


        boolean isAuthenticated();
        void logout();
        List<String> listUsernames();
        String getProgress(String username);
        void createAccount(String username, char[] password);
        void resetPassword(String username, char[] password);
        void resetTypingStatistics(String username);
        void resetHighScores();
    }

    private final Color blue = new Color(220, 235, 250);

    private final Backend backend;
    private final Runnable onBack;

    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final JPasswordField password = new JPasswordField(20);
    private final JLabel status = new JLabel("", SwingConstants.CENTER);

    /**
     * Creates the supervisor screen.
     *
     * @param backend supervisor and account operations
     * @param onBack main menu navigation action
     */
    public SupervisorPanel(Backend backend, Runnable onBack) {

        // AI assistance: helped structure the protected
        // Swing screens, validation and action callbacks.

        this.backend = Objects.requireNonNull(backend);
        this.onBack = Objects.requireNonNull(onBack);

        setLayout(new BorderLayout(20, 20));
        setBackground(blue);
pages.setBackground(blue);

        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        pages.add(createLoginPage(), "Login");
        pages.add(createControlsPage(), "Controls");

        add(pages, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        cards.show(pages, "Login");
    }

    /**
     * Starts a fresh supervisor login session.
     */
    public void open() {
        backend.logout();
        password.setText("");
        status.setText("");
        cards.show(pages, "Login");
    }

    private JPanel createLoginPage() {

 // improved the spacing when resizing the window and made the buttons more evenly spaced out.
 //centered the login screen

       JPanel page = new JPanel(new GridBagLayout());
    page.setBackground(blue);

    JPanel loginContent = new JPanel(new BorderLayout(0, 20));
    loginContent.setOpaque(false);

    page.setBackground(blue);

    loginContent.add(
        createHeading("Parent / Teacher Login"),
        BorderLayout.NORTH
    );

    JPanel fields = new JPanel(new BorderLayout(0, 10));
    fields.setOpaque(false);

    fields.add(
        new JLabel("Enter supervisor password:"),
        BorderLayout.NORTH
    );

    password.setPreferredSize(new Dimension(400, 40));
    fields.add(password, BorderLayout.CENTER);

    JPanel center = new JPanel(new GridBagLayout());
    center.setOpaque(false);
    center.add(fields);

    loginContent.add(center, BorderLayout.CENTER);

    JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 10));
    buttons.setOpaque(false);

    buttons.add(createButton("Submit", this::authenticate));

    buttons.add(createButton("Set Up Password", this::setupPassword));

    buttons.add(createButton("Back to Main Menu", this::leave));

    buttons.setPreferredSize(new Dimension(460, 140));

    password.addActionListener(e -> authenticate());

    loginContent.add(buttons, BorderLayout.SOUTH);

    page.add(loginContent);

    return page;
}




// Changed the heading to a purple colour to match the main menu.
// Evenly spaced out the buttons and made the login screen more centered
    private JPanel createControlsPage() {
        JPanel page = new JPanel(new GridBagLayout());
    page.setBackground(blue);

    JPanel controlsContent = new JPanel(new BorderLayout(0, 20));
    controlsContent.setOpaque(false);

    controlsContent.add(
        createHeading("Parent / Teacher Controls"),
        BorderLayout.NORTH
    );

    JPanel buttons = new JPanel(new GridLayout(6, 1, 0, 10));
    buttons.setOpaque(false);

    buttons.add(createButton("View Student Progress",
            () -> protectedAction(this::viewProgress)));

    buttons.add(createButton("Create Account",
            () -> protectedAction(this::createAccount)));

    buttons.add(createButton("Reset Password",
            () -> protectedAction(this::resetPassword)));

    buttons.add(createButton("Reset Typing Statistics",
            () -> protectedAction(this::resetStatistics)));

    buttons.add(createButton("Reset Global High Scores",
            () -> protectedAction(this::resetScores)));

    buttons.add(createButton("Return to Main Menu", this::leave));

    buttons.setPreferredSize(new Dimension(460, 260));

    controlsContent.add(buttons, BorderLayout.CENTER);

    page.add(controlsContent);

    return page;
}
// This will allow the supervisor to set up a password if one has not been configured yet.

    private void setupPassword() {

    if (backend.isConfigured()) {
        setStatus("Supervisor password is already configured.", false);
        return;
    }

    char[] newPassword = requestPassword();

    if (newPassword == null) {
        return;
    }

    try {
        backend.configurePassword(newPassword);
        setStatus("Password saved. Please log in.", true);

    } catch (RuntimeException e) {
        setStatus("Unable to save supervisor password.", false);

    } finally {
        Arrays.fill(newPassword, '\0');
    }
}


    private void authenticate() {
        char[] entered = password.getPassword();
        password.setText("");

        try {
            if (entered.length > 0
                    && backend.authenticate(entered)
                    && backend.isAuthenticated()) {

                setStatus("Supervisor access granted.", true);
                cards.show(pages, "Controls");

            } else {
                backend.logout();
                setStatus("Incorrect supervisor password.", false);
            }

        } catch (RuntimeException ex) {
            backend.logout();
            setStatus("Unable to authenticate.", false);
        } finally {
            Arrays.fill(entered, '\0');
        }
    }

    private void protectedAction(Runnable action) {
        try {
            if (!backend.isAuthenticated()) {
                open();
                setStatus("Supervisor authorization required.", false);
                return;
            }

            action.run();

        } catch (SecurityException ex) {
            open();
            setStatus("Supervisor authorization required.", false);

        } catch (RuntimeException ex) {
            setStatus("Operation failed. Please try again.", false);

            JOptionPane.showMessageDialog(
                    this,
                    "The operation could not be completed.\n"
                            + "Check the account or storage and try again.",
                    "Operation Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String selectPlayer() {
        List<String> usernames = backend.listUsernames();

        if (usernames.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "No player accounts");
            return null;
        }

        return (String) JOptionPane.showInputDialog(
                this,
                "Select a player:",
                "Student Accounts",
                JOptionPane.QUESTION_MESSAGE,
                null,
                usernames.toArray(),
                usernames.get(0)
        );
    }

    private void viewProgress() {
        String username = selectPlayer();

        if (username == null) {
            return;
        }

        JTextArea progress = new JTextArea(
                backend.getProgress(username), 14, 35);

        progress.setEditable(false);
        progress.setLineWrap(true);
        progress.setWrapStyleWord(true);
        progress.setCaretPosition(0);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(progress),
                "Progress: " + username,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void createAccount() {
        String username = JOptionPane.showInputDialog(
                this, "Enter new username:");

        if (username == null) {
            return;
        }

        if (username.isBlank()) {
            setStatus("Username cannot be blank.", false);
            return;
        }

        char[] newPassword = requestPassword();

        if (newPassword == null) {
            return;
        }

        try {
            backend.createAccount(username.trim(), newPassword);
            setStatus("Account created and saved.", true);
        } finally {
            Arrays.fill(newPassword, '\0');
        }
    }

    private void resetPassword() {
        String username = selectPlayer();

        if (username == null) {
            return;
        }

        char[] newPassword = requestPassword();

        if (newPassword == null) {
            return;
        }

        try {
            backend.resetPassword(username, newPassword);
            setStatus("Password updated and saved.", true);
        } finally {
            Arrays.fill(newPassword, '\0');
        }
    }

    private char[] requestPassword() {
        JPasswordField first = new JPasswordField(20);
        JPasswordField second = new JPasswordField(20);

        JPanel fields = new JPanel(new GridLayout(4, 1, 5, 5));

        fields.add(new JLabel("New password (minimum 8 characters):"));
        fields.add(first);
        fields.add(new JLabel("Confirm password:"));
        fields.add(second);

        int choice = JOptionPane.showConfirmDialog(
                this, fields, "Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        char[] p1 = first.getPassword();
        char[] p2 = second.getPassword();

        first.setText("");
        second.setText("");

        try {
            if (choice != JOptionPane.OK_OPTION) {
                Arrays.fill(p1, '\0');
                return null;
            }

            if (p1.length < 8 || !Arrays.equals(p1, p2)) {
                Arrays.fill(p1, '\0');
                setStatus(
                        "Passwords must match and contain at least 8 characters.",
                        false);
                return null;
            }

            return p1;

        } finally {
            Arrays.fill(p2, '\0');
        }
    }

    private void resetStatistics() {
        String username = selectPlayer();

        if (username == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Reset typing statistics for " + username + "?\n"
                        + "Level progress, coins, skins, badges and\n"
                        + "personal high score will be preserved.",
                "Confirm Statistics Reset",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            backend.resetTypingStatistics(username);
            setStatus("Typing statistics reset and saved.", true);
        }
    }

    private void resetScores() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Reset all players' personal high scores to zero?",
                "Confirm High Score Reset",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            backend.resetHighScores();
            setStatus("Global high scores reset and saved.", true);
        }
    }

    private void leave() {
        open();
        onBack.run();
    }


    // Changing the heading to a purple colour to match the main menu.


  private JLabel createHeading(String text) {
    JLabel label = new JLabel(text, SwingConstants.CENTER);
    label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));

    // Purple heading to match the main menu.
    label.setForeground(new Color(80, 50, 130));

    return label;
}


    private JButton createButton(String text, Runnable action) {

        Color buttonColor = new Color(230, 220, 250);

        if (text.equals("Submit")) {

            buttonColor = new Color(255, 230, 160); // Slightly darker

        } else if (text.equals("Set Up Password")) {

            buttonColor = new Color(195, 235, 255); // Slightly darker

        }

        // Using the same RoundedButton class as the main menu buttons to make the supervisor panel buttons look more consistent with the rest of the game.
         JButton button = new RoundedButton(text, buttonColor);

    button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
    button.addActionListener(e -> action.run());

    return button;
}


    private void setStatus(String message, boolean success) {
        status.setText(message);
        status.setForeground(success
                ? new Color(30, 120, 60)
                : new Color(180, 40, 40));
    }
}
