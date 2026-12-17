package com.quizarena.server;

import com.quizarena.common.Message;
import com.quizarena.common.Protocol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameManagerTest {

    private static final long WAIT = 3_000;

    private GameManager game;
    private RecordingPlayer alice;
    private RecordingPlayer bob;

    @BeforeEach
    void setUp() {
        game = new GameManager(new StubRepositories.Questions(10), new StubRepositories.Scores(),
                new GameSettings(3, 2, 50, 2, 4));
        alice = new RecordingPlayer();
        bob = new RecordingPlayer();
    }

    @Test
    void loginRulesAreApplied() {
        assertEquals(JoinResult.OK, game.join("alice", alice));
        assertEquals(JoinResult.NAME_TAKEN, game.join("alice", bob));
        assertEquals(JoinResult.INVALID_NAME, game.join("bad name", bob));
    }

    @Test
    void correctAnswersGivePointsAndDecideTheWinner() throws InterruptedException {
        game.join("alice", alice);
        game.join("bob", bob);
        game.requestStart("alice");

        for (int number = 1; number <= 3; number++) {
            alice.await(Protocol.QUESTION, WAIT);
            int correct = StubRepositories.Questions.get(number).correctIndex();
            game.submitAnswer("alice", number, correct);
            game.submitAnswer("bob", number, (correct + 1) % 4);
            alice.await(Protocol.REVEAL, WAIT);
        }

        Message end = alice.await(Protocol.END, WAIT);
        Map<String, Integer> scores = Message.decodeScores(end.field(1));
        assertEquals("alice", end.field(0));
        assertEquals(3, scores.get("alice"));
        assertEquals(0, scores.get("bob"));
    }
}
