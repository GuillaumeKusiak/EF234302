package com.quizarena.server;

import com.quizarena.common.Protocol;
import com.quizarena.server.db.Database;
import com.quizarena.server.db.SqliteQuestionRepository;
import com.quizarena.server.db.SqliteScoreRepository;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizServer {

    private final int port;
    private final GameManager game;
    private final ExecutorService clientPool = Executors.newCachedThreadPool();
    private final List<ClientHandler> handlers = new CopyOnWriteArrayList<>();
    private ServerSocket serverSocket;
    private volatile boolean running;

    public QuizServer(int port, GameManager game) {
        this.port = port;
        this.game = game;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        Thread acceptThread = new Thread(this::acceptLoop, "accept-loop");
        acceptThread.start();
        ServerLog.info("QuizArena server listening on port " + getPort());
    }

    public void stop() {
        if (!running) {
            return;
        }
        running = false;
        game.shutdown();
        handlers.forEach(ClientHandler::close);
        try {
            serverSocket.close();
        } catch (IOException ignored) {
            // Already closed
        }
        clientPool.shutdownNow();
        ServerLog.info("Server stopped");
    }

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, game);
                handlers.add(handler);
                clientPool.execute(() -> {
                    handler.run();
                    handlers.remove(handler);
                });
            } catch (SocketException e) {
                if (running) {
                    ServerLog.error("Accept failed: " + e.getMessage());
                }
            } catch (IOException e) {
                ServerLog.error("Accept failed: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : Protocol.DEFAULT_PORT;
        String dbFile = args.length > 1 ? args[1] : "quizarena.db";

        Database database = new Database(dbFile);
        database.initialize();
        GameManager game = new GameManager(
                new SqliteQuestionRepository(database),
                new SqliteScoreRepository(database),
                GameSettings.defaults());

        QuizServer server = new QuizServer(port, game);
        try {
            server.start();
        } catch (IOException e) {
            ServerLog.error("Cannot start server on port " + port + ": " + e.getMessage());
            System.exit(1);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
    }
}
