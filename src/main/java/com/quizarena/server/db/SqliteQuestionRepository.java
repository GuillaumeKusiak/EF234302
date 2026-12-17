package com.quizarena.server.db;

import com.quizarena.common.Question;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SqliteQuestionRepository implements QuestionRepository {

    private static final String SELECT_RANDOM =
            "SELECT id, text, choice_a, choice_b, choice_c, choice_d, correct FROM questions ORDER BY RANDOM() LIMIT ?";
    private static final String COUNT = "SELECT COUNT(*) FROM questions";
    private static final String INSERT =
            "INSERT INTO questions (text, choice_a, choice_b, choice_c, choice_d, correct) VALUES (?, ?, ?, ?, ?, ?)";

    private final Database database;

    public SqliteQuestionRepository(Database database) {
        this.database = database;
    }

    @Override
    public List<Question> findRandom(int count) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_RANDOM)) {
            statement.setInt(1, count);
            try (ResultSet rows = statement.executeQuery()) {
                List<Question> questions = new ArrayList<>();
                while (rows.next()) {
                    questions.add(toQuestion(rows));
                }
                return questions;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot load questions", e);
        }
    }

    @Override
    public int count() {
        try (Connection connection = database.connect();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(COUNT)) {
            return rows.next() ? rows.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot count questions", e);
        }
    }

    public void add(Question question) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            bind(statement, question);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot insert question", e);
        }
    }

    void seedIfEmpty(List<Question> questions) {
        if (count() == 0) {
            questions.forEach(this::add);
        }
    }

    private static void bind(PreparedStatement statement, Question question) throws SQLException {
        statement.setString(1, question.text());
        for (int i = 0; i < Question.CHOICE_COUNT; i++) {
            statement.setString(i + 2, question.choices().get(i));
        }
        statement.setInt(6, question.correctIndex());
    }

    private static Question toQuestion(ResultSet row) throws SQLException {
        List<String> choices = List.of(
                row.getString("choice_a"),
                row.getString("choice_b"),
                row.getString("choice_c"),
                row.getString("choice_d"));
        return new Question(row.getInt("id"), row.getString("text"), choices, row.getInt("correct"));
    }
}
