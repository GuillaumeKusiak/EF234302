package com.quizarena.client;

import com.quizarena.client.ui.LobbyPanel;
import com.quizarena.client.ui.LoginPanel;
import com.quizarena.client.ui.MainFrame;
import com.quizarena.client.ui.MainFrame.Screen;
import com.quizarena.client.ui.QuestionPanel;
import com.quizarena.client.ui.ResultPanel;
import com.quizarena.common.Message;
import com.quizarena.common.Protocol;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClientController implements ConnectionListener {

    private static final Map<String, String> ERROR_TEXT = Map.of(
            Protocol.ERR_INVALID_NAME, "Name must be 1-15 letters, digits, '_' or '-'.",
            Protocol.ERR_NAME_TAKEN, "This name is already used.",
            Protocol.ERR_GAME_IN_PROGRESS, "A game is in progress. Try again in a moment.",
            Protocol.ERR_SERVER_FULL, "The server is full.",
            Protocol.ERR_NOT_ENOUGH_PLAYERS, "At least " + Protocol.MIN_PLAYERS + " players are needed.",
            Protocol.ERR_NO_QUESTIONS, "The server has no questions available.");

    private final LoginPanel loginPanel = new LoginPanel(this::login);
    private final LobbyPanel lobbyPanel = new LobbyPanel(this::startGame);
    private final QuestionPanel questionPanel = new QuestionPanel(this::answer);
    private final ResultPanel resultPanel = new ResultPanel(this::backToLobby);
    private final MainFrame frame = new MainFrame(loginPanel, lobbyPanel, questionPanel, resultPanel, this::close);

    private ServerConnection connection;
    private String myName;
    private List<String> lobbyPlayers = List.of();
    private Screen screen = Screen.LOGIN;

    public void show() {
        frame.setVisible(true);
    }

    @Override
    public void onMessage(Message message) {
        SwingUtilities.invokeLater(() -> handle(message));
    }

    @Override
    public void onDisconnected(String reason) {
        SwingUtilities.invokeLater(() -> {
            questionPanel.stop();
            myName = null;
            loginPanel.reset();
            showScreen(Screen.LOGIN);
            JOptionPane.showMessageDialog(frame, reason, "Disconnected", JOptionPane.ERROR_MESSAGE);
        });
    }

    private void login(String name, String host, int port) {
        new Thread(() -> {
            try {
                if (connection == null || !connection.isOpen()) {
                    connection = new ServerConnection(this);
                    connection.connect(host, port);
                }
                connection.send(Message.of(Protocol.LOGIN, name));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() ->
                        loginPanel.showError("Cannot reach the server at " + host + ":" + port + "."));
            }
        }, "connect").start();
    }

    private void startGame() {
        connection.send(Message.of(Protocol.START));
    }

    private void answer(int questionNumber, int choice) {
        connection.send(Message.of(Protocol.ANSWER, questionNumber, choice));
    }

    private void backToLobby() {
        showScreen(Screen.LOBBY);
    }

    private void close() {
        if (connection != null) {
            connection.close();
        }
        System.exit(0);
    }

    private void handle(Message message) {
        switch (message.type()) {
            case Protocol.WELCOME -> onWelcome(message.field(0));
            case Protocol.PLAYERS -> onPlayers(Message.decodeList(message.field(0)));
            case Protocol.GAME_START -> onGameStart();
            case Protocol.QUESTION -> onQuestion(message);
            case Protocol.REVEAL -> questionPanel.reveal(message.intField(1));
            case Protocol.SCORES -> questionPanel.setScores(Message.decodeScores(message.field(0)), myName);
            case Protocol.END -> onEnd(message);
            case Protocol.LEFT -> onPlayerLeft(message.field(0));
            case Protocol.ERROR -> onError(message.field(0));
            default -> System.err.println("Unknown message: " + message);
        }
    }

    private void onWelcome(String name) {
        myName = name;
        lobbyPanel.setPlayerName(name);
        showScreen(Screen.LOBBY);
    }

    private void onPlayers(List<String> names) {
        lobbyPlayers = names;
        lobbyPanel.setPlayers(names, myName, Protocol.MIN_PLAYERS);
    }

    private void onGameStart() {
        Map<String, Integer> zeros = new LinkedHashMap<>();
        lobbyPlayers.forEach(name -> zeros.put(name, 0));
        questionPanel.setScores(zeros, myName);
        lobbyPanel.showMessage("Game is starting!", false);
    }

    private void onQuestion(Message message) {
        List<String> choices = List.of(message.field(4), message.field(5), message.field(6), message.field(7));
        questionPanel.showQuestion(message.intField(0), message.intField(1), message.intField(2), message.field(3), choices);
        showScreen(Screen.QUESTION);
    }

    private void onEnd(Message message) {
        questionPanel.stop();
        resultPanel.showResults(
                message.field(0),
                Message.decodeScores(message.field(1)),
                Message.decodeScores(message.field(2)),
                myName);
        showScreen(Screen.RESULT);
    }

    private void onPlayerLeft(String name) {
        String text = name + " left the game.";
        if (screen == Screen.QUESTION) {
            questionPanel.showMessage(text, true);
        } else {
            lobbyPanel.showMessage(text, true);
        }
    }

    private void onError(String code) {
        String text = ERROR_TEXT.getOrDefault(code, "Server error: " + code);
        if (myName == null) {
            loginPanel.showError(text);
        } else if (screen == Screen.QUESTION) {
            questionPanel.showMessage(text, true);
        } else {
            lobbyPanel.showMessage(text, true);
        }
    }

    private void showScreen(Screen next) {
        screen = next;
        frame.show(next);
    }
}
