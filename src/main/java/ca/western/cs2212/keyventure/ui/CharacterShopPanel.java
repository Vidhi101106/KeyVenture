package ca.western.cs2212.keyventure.ui;

import ca.western.cs2212.keyventure.account.CharacterShop;
import ca.western.cs2212.keyventure.account.Player;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * Allows the player to preview, purchase and equip cosmetic characters.
 * @author Vidhi Kothawala (feature integration)
 * AI assistance: ChatGPT provided the initial shop interface implementation.
 * Reuses the CharacterShop business logic originally implemented by Vaishnarvee.
 */
public final class CharacterShopPanel extends JPanel {
    private final CharacterShop shop = new CharacterShop();
    private final Runnable save;
    private final Runnable onBack;
    private final JLabel balance = new JLabel("", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel catalog = new JPanel(new GridLayout(0, 1, 8, 8));
    private final JButton retry = new JButton("Retry Save");
    private final JButton discard = new JButton("Discard Unsaved Change");
    private final JButton back = new JButton("Back");
    private Player player;
    private boolean pending;
    private int oldPoints;
    private List<String> oldSkins = List.of();
    private String oldEquipped;

    /**
     * Builds the shop screen with save and navigation callbacks.
     * @param save persistence operation
     * @param onBack action returning to the profile
     */
    public CharacterShopPanel(Runnable save, Runnable onBack) {
        this.save = Objects.requireNonNull(save);
        this.onBack = Objects.requireNonNull(onBack);
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        setBackground(new Color(224, 244, 255));
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        JLabel title = new JLabel("CHOOSE YOUR CHARACTER", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        header.add(title);
        header.add(balance);
        add(header, BorderLayout.NORTH);
        catalog.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(new JScrollPane(catalog), BorderLayout.CENTER);
        JPanel actions = new JPanel(new GridLayout(1, 0, 8, 8));
        actions.add(back);
        actions.add(retry);
        actions.add(discard);
        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.add(status, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        retry.addActionListener(e -> saveChange());
        discard.addActionListener(e -> discardChange());
        back.addActionListener(e -> {
            if (!pending) onBack.run();
        });
        retry.setVisible(false);
        discard.setVisible(false);
    }

    /**
     * Opens the shop for the current authenticated player.
     * @param player active profile
     */
    public void open(Player player) {
        this.player = Objects.requireNonNull(player);
        status.setText("Choose a character to unlock or equip.");
        pending = false;
        refresh();
    }

    /**
     * Updates the balance, catalog, ownership and equipped status.
     */
    private void refresh() {
        balance.setText("Reward points: " + player.getPoints()
                + " | Equipped: " + CharacterAppearance.name(player.getEquippedSkin()));
        catalog.removeAll();
        shop.getCharacterCatalog().forEach((id, price) -> {
            boolean owned = shop.isCharacterUnlocked(player, id);
            boolean equipped = id.equals(player.getEquippedSkin());
            JPanel row = new JPanel(new BorderLayout(12, 4));
            row.setBackground(new Color(244, 236, 255));
            row.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
            JPanel preview = new JPanel() {
                /** Draws a character preview. AI assistance: ChatGPT generated this method. */
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    CharacterAppearance.draw(g, id, getWidth() / 2, 12);
                }
            };
            preview.setOpaque(false);
            preview.setPreferredSize(new Dimension(80, 105));
            preview.getAccessibleContext().setAccessibleName(
                    CharacterAppearance.name(id) + " preview");
            row.add(preview, BorderLayout.WEST);
            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setOpaque(false);
            JLabel name = new JLabel(CharacterAppearance.name(id));
            name.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            info.add(name);
            info.add(new JLabel(equipped ? "Equipped" : owned ? "Owned"
                    : "Locked - " + price + " points"));
            row.add(info, BorderLayout.CENTER);
            JButton action = new JButton(equipped ? "Equipped" : owned ? "Equip" : "Unlock");
            action.setEnabled(!equipped && !pending);
            action.getAccessibleContext().setAccessibleName(
                    action.getText() + " " + CharacterAppearance.name(id));
            action.addActionListener(e -> change(id, owned));
            row.add(action, BorderLayout.EAST);
            catalog.add(row);
        });
        back.setEnabled(!pending);
        retry.setVisible(pending);
        discard.setVisible(pending);
        revalidate();
        repaint();
    }

    /**
     * Purchases or equips a character and attempts to persist the change. AI assistance: purchase and save handling.
     * @param id selected character
     * @param owned whether the character is already unlocked
     */
    private void change(String id, boolean owned) {
        if (pending) return;
        if (!owned && !shop.canPurchase(player, id)) {
            int shortfall = shop.getCharacterCost(id) - player.getPoints();
            status.setText("You need " + Math.max(0, shortfall) + " more points.");
            return;
        }
        oldPoints = player.getPoints();
        oldSkins = List.copyOf(player.getUnlockedSkins());
        oldEquipped = player.getEquippedSkin();
        boolean changed = owned ? shop.selectCharacter(player, id)
                : shop.purchaseCharacter(player, id);
        if (!changed) {
            status.setText("No change made.");
            return;
        }
        pending = true;
        saveChange();
    }

    /**
     * Saves the already-applied change; retries never deduct points again.
     */
    private void saveChange() {
        if (!pending) return;
        try {
            save.run();
            pending = false;
            status.setText("Progress saved successfully!");
        } catch (RuntimeException ex) {
            status.setText("Unable to save. Retry or discard the unsaved change.");
        }
        refresh();
    }

    /**
     * Restores the previous profile state when the player discards a failed save.
     */
    private void discardChange() {
        if (!pending) return;
        player.setPoints(oldPoints);
        player.setUnlockedSkins(oldSkins);
        player.setEquippedSkin(oldEquipped);
        pending = false;
        status.setText("Unsaved change discarded.");
        refresh();
    }
}
