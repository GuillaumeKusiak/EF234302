package com.quizarena.client;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class QuizClient {

    private QuizClient() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Default look and feel is fine
            }
            new ClientController().show();
        });
    }
}
