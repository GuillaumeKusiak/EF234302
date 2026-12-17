package com.quizarena.client.ui;

import com.quizarena.common.Protocol;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginPanel extends JPanel {

    public interface LoginAction {
        void login(String name, String host, int port);
    }

    private final JTextField nameField = new JTextField(15);
    private final JTextField hostField = new JTextField("localhost", 15);
    private final JTextField portField = new JTextField(String.valueOf(Protocol.DEFAULT_PORT), 15);
    private final JButton connectButton = Theme.button("Play", Theme.ACCENT);
    private final JLabel status = Theme.label(" ", Theme.BODY, Theme.DANGER);

    public LoginPanel(LoginAction action) {
        super(new GridBagLayout());
        Theme.panel(this);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridwidth = 2;
        c.gridx = 0;

        c.gridy = 0;
        add(Theme.label("QuizArena", Theme.TITLE, Theme.TEXT), c);
        c.gridy = 1;
        add(Theme.label("Real-time multiplayer quiz", Theme.BODY, Theme.MUTED), c);

        c.gridwidth = 1;
        addRow("Name", nameField, 2, c);
        addRow("Server", hostField, 3, c);
        addRow("Port", portField, 4, c);

        c.gridwidth = 2;
        c.gridx = 0;
        c.gridy = 5;
        c.insets = new Insets(18, 6, 6, 6);
        add(connectButton, c);
        c.gridy = 6;
        add(status, c);

        connectButton.addActionListener(e -> submit(action));
        nameField.addActionListener(e -> submit(action));
    }

    public void showError(String message) {
        status.setText(message);
        setBusy(false);
    }

    public void reset() {
        status.setText(" ");
        setBusy(false);
    }

    public void setBusy(boolean busy) {
        connectButton.setEnabled(!busy);
        connectButton.setText(busy ? "Connecting..." : "Play");
    }

    private void submit(LoginAction action) {
        String name = nameField.getText().trim();
        String host = hostField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter a name.");
            return;
        }
        try {
            int port = Integer.parseInt(portField.getText().trim());
            status.setText(" ");
            setBusy(true);
            action.login(name, host.isEmpty() ? "localhost" : host, port);
        } catch (NumberFormatException e) {
            showError("The port must be a number.");
        }
    }

    private void addRow(String text, JTextField field, int row, GridBagConstraints c) {
        field.setFont(Theme.BODY);
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        add(Theme.label(text, Theme.BODY, Theme.MUTED), c);
        c.gridx = 1;
        c.weightx = 1;
        add(field, c);
    }
}
