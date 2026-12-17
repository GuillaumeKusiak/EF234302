package com.quizarena.server;

import com.quizarena.common.Message;
import com.quizarena.common.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable, PlayerConnection {

    private final Socket socket;
    private final GameManager game;
    private final String address;
    private PrintWriter out;
    private String name;

    public ClientHandler(Socket socket, GameManager game) {
        this.socket = socket;
        this.game = game;
        this.address = socket.getRemoteSocketAddress().toString();
    }

    @Override
    public void run() {
        ServerLog.info("Connection from " + address);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            socket.setSoTimeout(Protocol.READ_TIMEOUT_MS);
            readLoop(in);
        } catch (SocketTimeoutException e) {
            ServerLog.info(label() + " timed out (no ping received)");
        } catch (IOException e) {
            ServerLog.info(label() + " connection lost: " + e.getMessage());
        } finally {
            disconnect();
        }
    }

    @Override
    public void send(String message) {
        PrintWriter writer = out;
        if (writer == null) {
            return;
        }
        synchronized (writer) {
            writer.println(message);
            if (writer.checkError()) {
                close();
            }
        }
    }

    private void readLoop(BufferedReader in) throws IOException {
        String line;
        while ((line = in.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }
            if (!handle(line)) {
                return;
            }
        }
        ServerLog.info(label() + " closed the connection");
    }

    private boolean handle(String line) {
        try {
            return dispatch(Message.parse(line));
        } catch (IllegalArgumentException e) {
            sendError(Protocol.ERR_UNKNOWN_COMMAND);
            return true;
        }
    }

    private boolean dispatch(Message message) {
        switch (message.type()) {
            case Protocol.PING -> send(Protocol.PONG);
            case Protocol.QUIT -> {
                ServerLog.info(label() + " quit");
                return false;
            }
            case Protocol.LOGIN -> login(message.field(0));
            case Protocol.START -> requireLogin(() -> game.requestStart(name));
            case Protocol.ANSWER -> requireLogin(() -> game.submitAnswer(name, message.intField(0), message.intField(1)));
            default -> sendError(Protocol.ERR_UNKNOWN_COMMAND);
        }
        return true;
    }

    private void login(String requestedName) {
        if (name != null) {
            sendError(Protocol.ERR_ALREADY_LOGGED_IN);
            return;
        }
        JoinResult result = game.join(requestedName, this);
        if (result == JoinResult.OK) {
            name = requestedName;
        } else {
            sendError(result.errorCode());
        }
    }

    private void requireLogin(Runnable action) {
        if (name == null) {
            sendError(Protocol.ERR_NOT_LOGGED_IN);
        } else {
            action.run();
        }
    }

    private void sendError(String code) {
        send(Message.of(Protocol.ERROR, code).encode());
    }

    private void disconnect() {
        if (name != null) {
            game.leave(name);
        }
        close();
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
            // Socket already closed
        }
    }

    private String label() {
        return name != null ? name : address;
    }
}
