package com.quizarena.server;

import com.quizarena.common.Question;
import com.quizarena.server.db.QuestionRepository;
import com.quizarena.server.db.ScoreEntry;
import com.quizarena.server.db.ScoreRepository;

import java.util.ArrayList;
import java.util.List;

public final class StubRepositories {

    private StubRepositories() {
    }

    public static class Questions implements QuestionRepository {

        private final int count;

        public Questions(int count) {
            this.count = count;
        }

        public static Question get(int number) {
            return new Question(number, "Question " + number, List.of("A", "B", "C", "D"), number % 4);
        }

        @Override
        public List<Question> findRandom(int limit) {
            List<Question> questions = new ArrayList<>();
            for (int i = 1; i <= Math.min(limit, count); i++) {
                questions.add(get(i));
            }
            return questions;
        }

        @Override
        public int count() {
            return count;
        }
    }

    public static class Scores implements ScoreRepository {

        @Override
        public void save(String player, int score) {
        }

        @Override
        public List<ScoreEntry> findTop(int limit) {
            return List.of();
        }
    }
}
