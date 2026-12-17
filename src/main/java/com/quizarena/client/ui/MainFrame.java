package com.quizarena.client.ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {

    public enum Screen { LOGIN, LOBBY, QUESTION, RESULT }

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    public MainFrame(LoginPanel login, LobbyPanel lobby, QuestionPanel question, ResultPanel result, Runnable onClose) {
        super("QuizArena");
        content.add(login, Screen.LOGIN.name());
        content.add(lobby, Screen.LOBBY.name());
        content.add(question, Screen.QUESTION.name());
        content.add(result, Screen.RESULT.name());
        setContentPane(content);

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                onClose.run();
            }
        });
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
    }

    public void show(Screen screen) {
        cards.show(content, screen.name());
    }
}
