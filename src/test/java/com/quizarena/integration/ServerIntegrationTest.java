package com.quizarena.integration;

import com.quizarena.client.ConnectionListener;
import com.quizarena.client.ServerConnection;
import com.quizarena.common.Message;
import com.quizarena.common.Protocol;
import com.quizarena.server.GameManager;
import com.quizarena.server.GameSettings;
import com.quizarena.server.QuizServer;
import com.quizarena.server.StubRepositories;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerIntegrationTest {

    private QuizServer server;
    private GameManager game;

    @BeforeEach
    void startServer() throws IOException {
        game = new GameManager(new StubRepositories.Questions(5), new StubRepositories.Scores(),
                new GameSettings(2, 2, 50, 2, 30));
        server = new QuizServer(0, game);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void twoClientsPlayAFullGameOverSockets() throws IOException {
        try (TestClient alice = login("alice"); TestClient bob = login("bob")) {
            alice.send("START");

            for (int number = 1; number <= 2; number++) {
                alice.await(Protocol.QUESTION);
                bob.await(Protocol.QUESTION);
                int correct = StubRepositories.Questions.get(number).correctIndex();
                alice.send("ANSWER|" + number + "|" + correct);
                bob.send("ANSWER|" + number + "|" + correct);
            }

            assertEquals("alice & bob", alice.await(Protocol.END).field(0));
        }
    }

    @Test
    void serverDetectsWhenAClientGoesDown() throws IOException {
        try (TestClient alice = login("alice")) {
            TestClient bob = login("bob");
            bob.close();
            assertEquals("bob", alice.await(Protocol.LEFT).field(0));
        }
    }

    @Test
    void clientDetectsWhenTheServerGoesDown() throws Exception {
        CountDownLatch disconnected = new CountDownLatch(1);
        ServerConnection connection = new ServerConnection(new ConnectionListener() {
            @Override
            public void onMessage(Message message) {
            }

            @Override
            public void onDisconnected(String reason) {
                disconnected.countDown();
            }
        });
        connection.connect("localhost", server.getPort());

        server.stop();

        assertTrue(disconnected.await(5, TimeUnit.SECONDS), "Client was not notified");
    }

    @Test
    void manyClientsCanJoinAtTheSameTime() throws Exception {
        int count = 20;
        ExecutorService pool = Executors.newFixedThreadPool(count);
        List<Future<TestClient>> clients = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String name = "player" + i;
            clients.add(pool.submit(() -> login(name)));
        }

        List<TestClient> connected = new ArrayList<>();
        for (Future<TestClient> client : clients) {
            connected.add(client.get(10, TimeUnit.SECONDS));
        }
        assertEquals(count, game.playerNames().size());

        for (TestClient client : connected) {
            client.close();
        }
        pool.shutdown();
    }

    private TestClient login(String name) throws IOException {
        TestClient client = new TestClient(server.getPort());
        client.send("LOGIN|" + name);
        assertEquals(name, client.await(Protocol.WELCOME).field(0));
        return client;
    }
}
