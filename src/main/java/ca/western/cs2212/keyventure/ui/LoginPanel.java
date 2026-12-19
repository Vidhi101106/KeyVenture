/*
 * Author: Yanet
 * Description: Creates the login screen for KeyVenture
 * Allows players to log in, create an account or return to the main menu.
 */


package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.Arrays;

import javax.swing.BorderFactory;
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



public class LoginPanel extends JPanel {

    private final Color purple = new Color(100, 61, 143);
    private final Color lavender = new Color(244, 236, 255);
    private final Color yellow = new Color(255, 220, 98);
    private final Color pink = new Color(255, 181, 205);


    /**
 * Creates the login screen with username and password fields,
 * login and create account buttons, and main menu navigation.
 */


    public LoginPanel() {

        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(224, 244, 255));
        setBorder(new EmptyBorder(20, 35, 20, 35));

        // Heading
        JPanel heading = new JPanel(new GridLayout(3, 1));
        heading.setOpaque(false);

        heading.add(createLabel("KEY VENTURE", 17));
        heading.add(createLabel("Welcome Back!", 28));
        heading.add(createLabel("Log in to continue your adventure.", 14));

        add(heading, BorderLayout.NORTH);

        // Login form
        JPanel form = new JPanel(new GridLayout(6, 1, 0, 10));
        form.setBackground(lavender);
        form.setPreferredSize(new Dimension(350, 300));

        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(purple),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();

        form.add(createLabel("Username", 15));
        form.add(username);

        form.add(createLabel("Password", 15));
        form.add(password);

        JButton login = new RoundedButton("LOG IN", yellow);
        JButton createAccount = new RoundedButton("CREATE ACCOUNT", pink);

        form.add(login);
        form.add(createAccount);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(form);

        add(center, BorderLayout.CENTER);

        // Bottom section
        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 10));
        bottom.setOpaque(false);

        JButton back = new RoundedButton("MAIN MENU", lavender);

        JPanel backPanel = new JPanel();
        backPanel.setOpaque(false);
        backPanel.add(back);

        bottom.add(backPanel);
        bottom.add(createLabel(
            "Team 5 | CS2212 | Western University | Fall 2026", 11));

        add(bottom, BorderLayout.SOUTH);

            /**
             * Login validation. This will let players log in with their username and password. 
             * If the credentials are wrong, an error message will show.
             * If the credentials are correct, the player will be taken to their profile page.
             */ 

            login.addActionListener(e -> {

    String name = username.getText().trim();
    char[] secret = password.getPassword();

    try {
        if (name.isEmpty() || secret.length == 0) {
            JOptionPane.showMessageDialog(this,
                "Please enter your username and password.");
            return;
        }

        Window window = SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {

            MainFrame frame = (MainFrame) window;

            Player player = frame.getAccountManager().login(name, secret);

            if (player != null) {
                username.setText("");
                frame.openPlayerProfile(player);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Incorrect username or password.");
            }
        }
    } catch (java.io.UncheckedIOException ex) {
        JOptionPane.showMessageDialog(this,
            "Unable to load player accounts.");
    } finally {
        Arrays.fill(secret, '\0');
        password.setText("");
    }
});

password.addActionListener(e -> login.doClick());
       


        createAccount.addActionListener(e ->
            goToPage("Create Account"));

        back.addActionListener(e ->
            goToPage("Main Menu"));
    }

    //Makes a purple label with the specified text and font size.

    private JLabel createLabel(String text, int size) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(purple);

        return label;
    }


    //Takes the user to the specified page in the main frame. This is used for navigation between different screens in the application.
    
    private void goToPage(String page) {

        Window window = SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage(page);
        }
    }
}