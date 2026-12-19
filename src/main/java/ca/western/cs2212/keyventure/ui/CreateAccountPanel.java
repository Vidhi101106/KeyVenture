/**
 * Author: Yanet
 * /Description: Creates the account creation screen for KeyVenture
 * Allows players to create an account or return to the login screen.
 */




package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.UncheckedIOException;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import ca.western.cs2212.keyventure.account.Player;



public class CreateAccountPanel extends JPanel {

    private final Color purple = new Color(100, 61, 143);
    private final Color lavender = new Color(244, 236, 255);
    private final Color yellow = new Color(255, 220, 98);

    private JTextField nameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;


    // Creates the account creation screen with username and password fields,
    
    public CreateAccountPanel() {

        setLayout(new BorderLayout(0, 15));

        setBackground(new Color(224, 244, 255));
        setBorder(new EmptyBorder(20, 35, 20, 35));

        // Heading
        JPanel heading = new JPanel(new GridLayout(2, 1));
        heading.setOpaque(false);

        heading.add(createLabel("Join the Adventure!", 28));
        heading.add(createLabel("Create your explorer account.", 14));

        add(heading, BorderLayout.NORTH);

        // Account form
        JPanel form = new JPanel(new GridLayout(7, 1, 0, 8));
        form.setBackground(lavender);
        form.setPreferredSize(new Dimension(350, 330));
        form.setBorder(new EmptyBorder(15, 20, 15, 20));

        nameField = new JTextField();
        passwordField = new JPasswordField();
        confirmField = new JPasswordField();

        form.add(createLabel("Username", 15));
        form.add(nameField);

        form.add(createLabel("Password", 15));
        form.add(passwordField);

        form.add(createLabel("Confirm Password", 15));
        form.add(confirmField);

        JButton create = new RoundedButton("CREATE ACCOUNT", yellow);
        create.addActionListener(e -> checkAccountDetails());


        // Allows pressing Enter in the confirm password field to trigger account creation.

        confirmField.addActionListener(e -> create.doClick());

        form.add(create);


        // Center the form in the panel
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(form);

        add(center, BorderLayout.CENTER);

        // Back button
        JButton back = new RoundedButton("BACK TO LOGIN", lavender);
        back.addActionListener(e -> goBackToLogin());

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(back);

        add(bottom, BorderLayout.SOUTH);
    }


    //My private methods below are used to handle account creation, label creation, warning messages, and navigation back to the login screen.
    // It is checking to see if the username and password information has been filled in correctly and if the passwords match.
    //  If everything is correct, it creates a new account and navigates to the player profile page. If there are any issues, it shows a warning message.
    private void checkAccountDetails() {

        String username = nameField.getText().trim();
        char[] password = passwordField.getPassword();
        char[] confirmation = confirmField.getPassword();

        try {


            //Testing to see if the username or password fields are empty or don't match
            if (username.isEmpty() || password.length == 0
                    || confirmation.length == 0) {

                showWarning("Please fill in all three fields.");
                return;
            }


            if (!Arrays.equals(password, confirmation)) {
                showWarning("Passwords do not match.");
                return;
            }

            Window window = SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {

                MainFrame frame = (MainFrame) window;


                // If all checks pass, create the account using account manager and navigate to the player profile page
                Player player = frame.getAccountManager()
                    .createAccount(username, password);

                JOptionPane.showMessageDialog(this,
                    "Your account has been created!");

                nameField.setText("");

                frame.openPlayerProfile(player);
            }

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (UncheckedIOException e) {

            showWarning("Unable to save your account."); // Handle file I/O errors

        } finally {


            // Clear sensitive data from memory for security purposes 

            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');

            passwordField.setText("");
            confirmField.setText("");
        }
    }


    // This creates a purple label with the specified text and font size. It is used for headings and field labels in the account creation form.


    private JLabel createLabel(String text, int size) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(purple);

        return label;
    }


    // This method shows a warning message dialog with the specified message
    // It is used to inform the user of any issues with their account creation input

    
    private void showWarning(String message) {

        JOptionPane.showMessageDialog(this, message,
            "Check Your Details", JOptionPane.WARNING_MESSAGE);
    }

    private void goBackToLogin() {

        Window window = SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage("Login");
        }
    }
}