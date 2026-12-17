package com.quizarena.client;

import com.quizarena.common.Message;
import com.quizarena.common.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ServerConnection {

    private static final int CONNECT_TIMEOUT_MS = 3_000;

    private final ConnectionListener listener;
    private final AtomicBoolean open = new AtomicBoolean(false);
    private Socket socket;
    private PrintWriter out;
    private ScheduledExecutorService pinger;

    public ServerConnection(ConnectionListener listener) {
        this.listener = listener;
    }

    public void connect(String host, int port) throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
        socket.setSoTimeout(Protocol.READ_TIMEOUT_MS);
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        open.set(true);

        Thread reader = new Thread(() -> readLoop(in), "server-reader");
        reader.setDaemon(true);
        reader.start();
        startPinging();
    }

    public boolean isOpen() {
        return open.get();
    }

    public void send(Message message) {
        if (!isOpen()) {
            return;
        }
        synchronized (out) {
            out.println(message.encode());
            if (out.checkError()) {
                closeWithReason("Connection to the server was lost.");
            }
        }
    }

    public void close() {
        if (isOpen()) {
            send(Message.of(Protocol.QUIT));
        }
        shutdown();
    }

    private void readLoop(BufferedReader in) {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                handleLine(line);
            }
            closeWithReason("The server closed the connection.");
        } catch (SocketTimeoutException e) {
            closeWithReason("The server is not responding.");
        } catch (IOException e) {
            closeWithReason("Connection to the server was lost.");
        }
    }

    private void handleLine(String line) {
        if (line.isBlank()) {
            return;
        }
        try {
            Message message = Message.parse(line);
            if (Protocol.SHUTDOWN.equals(message.type())) {
                closeWithReason("The server is shutting down.");
            } else if (!Protocol.PONG.equals(message.type())) {
                listener.onMessage(message);
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Ignored malformed message: " + line);
        }
    }

    private void startPinging() {
        pinger = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "pinger");
            thread.setDaemon(true);
            return thread;
        });
        pinger.scheduleAtFixedRate(() -> send(Message.of(Protocol.PING)),
                0, Protocol.PING_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    private void closeWithReason(String reason) {
        if (shutdown()) {
            listener.onDisconnected(reason);
        }
    }

    private boolean shutdown() {
        if (!open.compareAndSet(true, false)) {
            return false;
        }
        if (pinger != null) {
            pinger.shutdownNow();
        }
        try {
            socket.close();
        } catch (IOException ignored) {
            // Already closed
        }
        return true;
    }
}
