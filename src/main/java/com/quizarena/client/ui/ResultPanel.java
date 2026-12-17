package com.quizarena.client.ui;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.Map;

public class ResultPanel extends JPanel {

    private final JLabel winner = Theme.label(" ", Theme.TITLE, Theme.TEXT);
    private final DefaultListModel<String> finalScores = new DefaultListModel<>();
    private final DefaultListModel<String> topScores = new DefaultListModel<>();

    public ResultPanel(Runnable onBackToLobby) {
        super(new BorderLayout(0, 16));
        Theme.panel(this);

        JPanel lists = new JPanel(new GridLayout(1, 2, 16, 0));
        lists.setOpaque(false);
        lists.add(column("This game", finalScores));
        lists.add(column("All-time top 5", topScores));

        JButton back = Theme.button("Back to lobby", Theme.ACCENT);
        back.addActionListener(e -> onBackToLobby.run());

        add(winner, BorderLayout.NORTH);
        add(lists, BorderLayout.CENTER);
        add(back, BorderLayout.SOUTH);
    }

    public void showResults(String winners, Map<String, Integer> scores, Map<String, Integer> top, String me) {
        boolean iWon = Arrays.asList(winners.split(" & ")).contains(me);
        winner.setForeground(iWon ? Theme.SUCCESS : Theme.TEXT);
        winner.setText(iWon ? "You win!" : winners + " wins!");
        fill(finalScores, scores);
        fill(topScores, top);
    }

    private static void fill(DefaultListModel<String> model, Map<String, Integer> scores) {
        model.clear();
        int rank = 1;
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            model.addElement(rank++ + ". " + entry.getKey() + " - " + entry.getValue() + " pts");
        }
    }

    private static JPanel column(String title, DefaultListModel<String> model) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.add(Theme.label(title, Theme.HEADING, Theme.MUTED), BorderLayout.NORTH);
        panel.add(Theme.list(model), BorderLayout.CENTER);
        return panel;
    }
}
