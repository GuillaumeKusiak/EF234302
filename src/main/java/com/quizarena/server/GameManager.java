package com.quizarena.server;

import com.quizarena.common.Message;
import com.quizarena.common.Protocol;
import com.quizarena.common.Question;
import com.quizarena.server.db.QuestionRepository;
import com.quizarena.server.db.RepositoryException;
import com.quizarena.server.db.ScoreEntry;
import com.quizarena.server.db.ScoreRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class GameManager {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]{1,15}");
    private static final int TOP_SCORES = 5;

    private final QuestionRepository questions;
    private final ScoreRepository scores;
    private final GameSettings settings;

    private final Map<String, PlayerConnection> players = new LinkedHashMap<>();
    private final Map<String, Integer> points = new LinkedHashMap<>();
    private final Set<String> answered = new HashSet<>();

    private boolean playing;
    private Question currentQuestion;
    private int currentNumber;
    private Thread gameThread;

    public GameManager(QuestionRepository questions, ScoreRepository scores, GameSettings settings) {
        this.questions = questions;
        this.scores = scores;
        this.settings = settings;
    }

    public synchronized JoinResult join(String name, PlayerConnection connection) {
        if (name == null || !VALID_NAME.matcher(name).matches()) {
            return JoinResult.INVALID_NAME;
        }
        if (players.containsKey(name)) {
            return JoinResult.NAME_TAKEN;
        }
        if (playing) {
            return JoinResult.GAME_IN_PROGRESS;
        }
        if (players.size() >= settings.maxPlayers()) {
            return JoinResult.SERVER_FULL;
        }
        players.put(name, connection);
        connection.send(Message.of(Protocol.WELCOME, name).encode());
        broadcastPlayers();
        ServerLog.info(name + " joined (" + players.size() + " players)");
        return JoinResult.OK;
    }

    public synchronized void leave(String name) {
        if (players.remove(name) == null) {
            return;
        }
        points.remove(name);
        answered.remove(name);
        ServerLog.info(name + " left (" + players.size() + " players)");
        broadcast(Message.of(Protocol.LEFT, name));
        broadcastPlayers();
        notifyAll();
    }

    public synchronized void requestStart(String name) {
        PlayerConnection requester = players.get(name);
        if (requester == null) {
            return;
        }
        if (playing) {
            requester.send(Message.of(Protocol.ERROR, Protocol.ERR_GAME_IN_PROGRESS).encode());
            return;
        }
        if (players.size() < settings.minPlayers()) {
            requester.send(Message.of(Protocol.ERROR, Protocol.ERR_NOT_ENOUGH_PLAYERS).encode());
            return;
        }
        playing = true;
        ServerLog.info(name + " started a game with " + players.size() + " players");
        gameThread = new Thread(this::runGame, "game-loop");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    public synchronized void submitAnswer(String name, int questionNumber, int choice) {
        if (currentQuestion == null || questionNumber != currentNumber || !players.containsKey(name)) {
            return;
        }
        if (!answered.add(name)) {
            return;
        }
        if (currentQuestion.isCorrect(choice)) {
            points.merge(name, 1, Integer::sum);
        }
        notifyAll();
    }

    public synchronized void shutdown() {
        broadcast(Message.of(Protocol.SHUTDOWN));
        players.clear();
        if (gameThread != null) {
            gameThread.interrupt();
        }
    }

    public synchronized boolean isPlaying() {
        return playing;
    }

    public synchronized List<String> playerNames() {
        return new ArrayList<>(players.keySet());
    }

    private void runGame() {
        try {
            List<Question> round = loadQuestions();
            if (round.isEmpty()) {
                return;
            }
            startRound(round.size());
            for (int i = 0; i < round.size() && hasPlayers(); i++) {
                askQuestion(round.get(i), i + 1, round.size());
                Thread.sleep(settings.pauseMillis());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            finishGame();
        }
    }

    private List<Question> loadQuestions() {
        try {
            List<Question> round = questions.findRandom(settings.questionCount());
            if (round.isEmpty()) {
                broadcastError(Protocol.ERR_NO_QUESTIONS);
            }
            return round;
        } catch (RepositoryException e) {
            ServerLog.error(e.getMessage());
            broadcastError(Protocol.ERR_NO_QUESTIONS);
            return List.of();
        }
    }

    private synchronized void startRound(int total) {
        points.clear();
        players.keySet().forEach(name -> points.put(name, 0));
        broadcast(Message.of(Protocol.GAME_START, total, settings.questionSeconds()));
    }

    /**
     * Sends a question to every player, then blocks until all remaining players
     * have answered or the time is over. wait() releases the lock so that
     * answer and leave calls from client threads can still get in.
     */
    private synchronized void askQuestion(Question question, int number, int total) throws InterruptedException {
        currentQuestion = question;
        currentNumber = number;
        answered.clear();

        List<Object> fields = new ArrayList<>(List.of(number, total, settings.questionSeconds(), question.text()));
        fields.addAll(question.choices());
        broadcast(Message.of(Protocol.QUESTION, fields.toArray()));

        long deadline = System.currentTimeMillis() + settings.questionSeconds() * 1000L;
        long remaining = deadline - System.currentTimeMillis();
        while (!everyoneAnswered() && remaining > 0) {
            wait(remaining);
            remaining = deadline - System.currentTimeMillis();
        } 

        currentQuestion = null;
        broadcast(Message.of(Protocol.REVEAL, number, question.correctIndex()));
        broadcast(Message.of(Protocol.SCORES, Message.encodeScores(ranking())));
    }

    private synchronized void finishGame() {
        Map<String, Integer> finalScores = ranking();
        saveScores(finalScores);
        if (!players.isEmpty() && !finalScores.isEmpty()) {
            broadcast(Message.of(Protocol.END, winners(finalScores), Message.encodeScores(finalScores), encodeTop()));
        }
        playing = false;
        currentQuestion = null;
        gameThread = null;
        points.clear();
        broadcastPlayers();
        ServerLog.info("Game finished");
    }

    private void saveScores(Map<String, Integer> finalScores) {
        try {
            finalScores.forEach(scores::save);
        } catch (RepositoryException e) {
            ServerLog.error(e.getMessage());
        }
    }

    private String encodeTop() {
        try {
            List<String> pairs = new ArrayList<>();
            for (ScoreEntry entry : scores.findTop(TOP_SCORES)) {
                pairs.add(entry.player() + Protocol.PAIR_SEPARATOR + entry.score());
            }
            return String.join(Protocol.LIST_SEPARATOR, pairs);
        } catch (RepositoryException e) {
            ServerLog.error(e.getMessage());
            return "";
        }
    }

    private Map<String, Integer> ranking() {
        Map<String, Integer> sorted = new LinkedHashMap<>();
        points.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .forEach(entry -> sorted.put(entry.getKey(), entry.getValue()));
        return sorted;
    }

    private static String winners(Map<String, Integer> ranking) {
        int best = ranking.values().iterator().next();
        List<String> names = new ArrayList<>();
        ranking.forEach((name, score) -> {
            if (score == best) {
                names.add(name);
            }
        });
        return String.join(" & ", names);
    }

    private boolean everyoneAnswered() {
        return answered.containsAll(players.keySet());
    }

    private synchronized boolean hasPlayers() {
        return !players.isEmpty();
    }

    private void broadcastPlayers() {
        broadcast(Message.of(Protocol.PLAYERS, String.join(Protocol.LIST_SEPARATOR, players.keySet())));
    }

    private void broadcastError(String code) {
        broadcast(Message.of(Protocol.ERROR, code));
    }

    private void broadcast(Message message) {
        String line = message.encode();
        for (PlayerConnection connection : new ArrayList<>(players.values())) {
            connection.send(line);
        }
    }
}
