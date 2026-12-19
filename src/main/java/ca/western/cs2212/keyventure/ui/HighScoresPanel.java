package ca.western.cs2212.keyventure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Displays the ten highest personal best scores
 * among locally stored player accounts.
 *
 * @author Team 5
 * @author Vidhi (original panel)
 * @author Yanet (GUI styling)
 * AI assistance: ChatGPT helped with code implementation; team revisions followed.
 */
public final class HighScoresPanel extends JPanel {

    /** Represents one player's leaderboard entry. */
    public record ScoreEntry(String username, int score) {
    }

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Rank", "Username", "Score"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JLabel status = new JLabel("", SwingConstants.CENTER);

    /**
     * Creates the leaderboard screen.
     *
     * @param onBack action for returning to the main menu
     *
     * AI assistance: helped with the updated colours, sizing,
     * table formatting and rounded button layout.
     */
    public HighScoresPanel(Runnable onBack) {

        // AI assistance: helped structure the Swing table,
        // sorting logic and empty/error states.

        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        // Changed the background colour to match the rest of the game.
        setBackground(new Color(220, 235, 250));

        JLabel heading = new JLabel("High Scores", SwingConstants.CENTER);

        // Increased the size of the heading and kept the text black.
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        heading.setForeground(Color.BLACK);

        add(heading, BorderLayout.NORTH);

        JTable table = new JTable(model);

        // Increased the height of each row and the font size
        // to make the scores easier to read.
        table.setRowHeight(45);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);

        table.getTableHeader().setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 18));

        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);

        // Changed the colour of the table headings to light purple
        // so that it matches the colours used in the other screens.
        DefaultTableCellRenderer header =
                new DefaultTableCellRenderer();

        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setBackground(new Color(230, 220, 250));
        header.setForeground(Color.BLACK);
        header.setOpaque(true);

        table.getTableHeader().setDefaultRenderer(header);
        table.getTableHeader().setPreferredSize(
                new Dimension(0, 45));

        // Used ChatGPT to help give me different colours for the three players based on their ranking
        DefaultTableCellRenderer rows =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column);

                // Centred the text in each column.
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(Color.BLACK);

                if (!isSelected) {

                    if (row == 0) {
                        // Light yellow for first place.
                        setBackground(new Color(255, 230, 160));

                    } else if (row == 1) {
                        // Light grey for second place.
                        setBackground(new Color(225, 225, 235));

                    } else if (row == 2) {
                        // Light orange for third place.
                        setBackground(new Color(255, 218, 185));

                    } else {
                        // The remaining players will have a white background.
                        setBackground(Color.WHITE);
                    }

                } else {
                    setBackground(new Color(195, 220, 250));
                }

                return this;
            }
        };

        // Applied the same formatting to all three columns.
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i)
                    .setCellRenderer(rows);
        }

        // Changed the grid lines to make the table look cleaner.
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(210, 200, 225));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(150, 85, 155), 2));

        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);

        // Changed the back button to a rounded button
        // so that it matches the rest of the game.
        JButton back = new RoundedButton(
                "Back to Main Menu",
                new Color(230, 220, 250)
        );

        back.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        back.setForeground(Color.BLACK);
        back.setPreferredSize(new Dimension(280, 45));
        back.addActionListener(event -> onBack.run());

        // Added another panel to keep the button centred
        // and prevent it from stretching when the window is enlarged.
        JPanel backPanel = new JPanel();
        backPanel.setOpaque(false);
        backPanel.add(back);

        // Increased the font size of the status message.
        status.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        status.setForeground(Color.BLACK);

        JPanel footer = new JPanel(new BorderLayout(10, 10));

        // Made the footer transparent to match the blue background.
        footer.setOpaque(false);
        footer.add(status, BorderLayout.NORTH);
        footer.add(backPanel, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);

        status.setText("No scores yet");
    }

    /**
     * Reloads and displays the leaderboard.
     * Scores are sorted descending, with alphabetical
     * usernames used to break ties.
     *
     * @param scoreSource supplies current leaderboard entries
     */
    public void refreshScores(Supplier<List<ScoreEntry>> scoreSource) {

        model.setRowCount(0);

        // Changed the normal status message colour to black.
        status.setForeground(Color.BLACK);

        try {
            List<ScoreEntry> scores = scoreSource.get().stream()
                    .sorted(Comparator.comparingInt(ScoreEntry::score)
                            .reversed()
                            .thenComparing(ScoreEntry::username,
                                    String.CASE_INSENSITIVE_ORDER)
                            .thenComparing(ScoreEntry::username))
                    .limit(10)
                    .toList();

            if (scores.isEmpty()) {
                status.setText("No scores yet");
                return;
            }

            for (int i = 0; i < scores.size(); i++) {
                ScoreEntry entry = scores.get(i);

                model.addRow(new Object[]{
                        i + 1,
                        entry.username(),
                        entry.score()
                });
            }

            status.setText("Top " + scores.size() + " Players");

        } catch (RuntimeException exception) {
            model.setRowCount(0);
            status.setForeground(new Color(180, 40, 40));
            status.setText("Scores unavailable");
        }
    }
}