package com.quizarena.integration;

import com.quizarena.common.Message;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

class TestClient implements AutoCloseable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    TestClient(int port) throws IOException {
        socket = new Socket("localhost", port);
        socket.setSoTimeout(5_000);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    void send(String line) {
        out.println(line);
    }

    Message await(String type) throws IOException {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                Message message = Message.parse(line);
                if (message.type().equals(type)) {
                    return message;
                }
            }
        } catch (SocketTimeoutException e) {
            throw new AssertionError("Timed out waiting for " + type);
        }
        throw new AssertionError("Connection closed while waiting for " + type);
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
