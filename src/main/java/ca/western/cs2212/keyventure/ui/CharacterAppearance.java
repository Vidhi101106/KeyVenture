package ca.western.cs2212.keyventure.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Locale;

/**
 * Draws the same cosmetic character in the shop preview and gameplay.
 * @author Vidhi Kothawala (feature integration)
 * AI assistance: ChatGPT provided the initial drawing implementation, based on the existing character.
 */
final class CharacterAppearance {
    /** Prevents creation of an instance. */
    private CharacterAppearance() {}

    /**
     * Returns a readable character name.
     * @param skin character identifier
     * @return name for display
     */
    static String name(String skin) {
        if (skin == null || skin.isBlank() || skin.equals("default")) {
            return "Explorer";
        }
        return skin.substring(0, 1).toUpperCase(Locale.ROOT) + skin.substring(1);
    }

    /**
     * Draws a 50 by 90 pixel character, with cosmetic accessories.
     * @param g drawing context
     * @param skin character identifier
     * @param x horizontal centre
     * @param y top of the character head
     */
    static void draw(Graphics g, String skin, int x, int y) {
        String id = skin == null ? "default" : skin;
        Color body = switch (id) {
            case "knight" -> new Color(105, 120, 150);
            case "mage" -> new Color(50, 100, 185);
            case "ranger" -> new Color(45, 140, 80);
            case "dragon" -> new Color(185, 60, 50);
            default -> new Color(100, 61, 143);
        };
        g.setColor(body);
        g.fillRoundRect(x - 25, y + 40, 50, 50, 15, 15);
        g.setColor(id.equals("dragon") ? new Color(240, 145, 75)
                : new Color(255, 207, 153));
        g.fillOval(x - 25, y, 50, 50);
        g.setColor(body.darker());
        switch (id) {
            case "knight" -> {
                g.fillRoundRect(x - 25, y, 50, 13, 8, 8);
                g.fillRect(x - 25, y + 10, 7, 30);
                g.fillRect(x + 18, y + 10, 7, 30);
            }
            case "mage" -> g.fillPolygon(
                    new int[]{x - 25, x + 25, x + 5},
                    new int[]{y + 13, y + 13, y - 10}, 3);
            case "ranger" -> {
                g.fillRect(x - 25, y + 3, 50, 12);
                g.fillOval(x + 12, y - 9, 9, 20);
            }
            case "dragon" -> {
                g.fillPolygon(new int[]{x - 25, x - 10, x - 12},
                        new int[]{y + 12, y + 4, y - 9}, 3);
                g.fillPolygon(new int[]{x + 25, x + 10, x + 12},
                        new int[]{y + 12, y + 4, y - 9}, 3);
            }
            default -> { }
        }
        g.setColor(Color.BLACK);
        g.fillOval(x - 12, y + 18, 5, 5);
        g.fillOval(x + 7, y + 18, 5, 5);
    }
}
