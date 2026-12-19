/**
 * Author: Yanet 
 * Description: Creates custom rounded buttons that have a visible outline when selected with the keyboard
 * 
 */


package ca.western.cs2212.keyventure.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.JButton;


 /**
     * Creates a rounded button with the given text and color and refresh the button when focus changes.
     */


public class RoundedButton extends JButton {

    private final Color buttonColor;

   


    public RoundedButton(String text, Color color) {
        super(text);
        this.buttonColor = color;

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);

        // Refreshes the button when keyboard focus changes. 
        // This was added as a result of an issue where border does not show up 


        // Refreshes the button when it gains focus 
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }


            //; refereshes button when it loses focus 
            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    /**
     * Draws the custom rounded button background.
     * AI assistance: ChatGPT helped add the keyboard focus outline, specifically which numbers to unput in the getHeight()
     *
     * @param g graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(buttonColor);

        g2.fillRoundRect(
            0, 0, getWidth() - 1, getHeight() - 1, 45, 45
        );

        g2.setColor(new Color(100, 75, 120));
        g2.drawRoundRect(
            0, 0, getWidth() - 1, getHeight() - 1, 45, 45
        );

        // This allows players to see which button is selected when pressing Tab.
        // Used ChatGPT to help add a visible focus outline for keyboard navigation, specifically then numbers i need to use in getWidth and getHeight 
        if (hasFocus()) {
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(3));

            g2.drawRoundRect(
                4, 4, getWidth() - 9, getHeight() - 9, 35, 35
            );
        }

        g2.dispose();

        super.paintComponent(g);
    }
}