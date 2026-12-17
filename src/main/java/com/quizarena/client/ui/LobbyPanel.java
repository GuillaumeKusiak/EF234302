package com.quizarena.client.ui;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

public class LobbyPanel extends JPanel {

    private final JLabel welcome = Theme.label(" ", Theme.HEADING, Theme.TEXT);
    private final JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private final DefaultListModel<String> players = new DefaultListModel<>();
    private final JButton startButton = Theme.button("Start game", Theme.SUCCESS);

    public LobbyPanel(Runnable onStart) {
        super(new BorderLayout(0, 16));
        Theme.panel(this);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(welcome);
        header.add(Theme.label("Players in the lobby", Theme.BODY, Theme.MUTED));

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.add(startButton, BorderLayout.CENTER);
        footer.add(status, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(Theme.list(players), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        startButton.addActionListener(e -> onStart.run());
    }

    public void setPlayerName(String name) {
        welcome.setText("Welcome, " + name + "!");
    }

    public void setPlayers(List<String> names, String me, int minPlayers) {
        players.clear();
        names.forEach(name -> players.addElement(name.equals(me) ? name + "  (you)" : name));
        boolean enough = names.size() >= minPlayers;
        startButton.setEnabled(enough);
        status.setForeground(Theme.MUTED);
        status.setText(enough
                ? names.size() + " players ready. Anyone can start the game."
                : "Waiting for at least " + minPlayers + " players...");
    }

    public void showMessage(String message, boolean error) {
        status.setForeground(error ? Theme.DANGER : Theme.MUTED);
        status.setText(message);
    }
}
