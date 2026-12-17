package com.quizarena.server.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String CREATE_QUESTIONS = """
            CREATE TABLE IF NOT EXISTS questions (
                id       INTEGER PRIMARY KEY AUTOINCREMENT,
                text     TEXT    NOT NULL,
                choice_a TEXT    NOT NULL,
                choice_b TEXT    NOT NULL,
                choice_c TEXT    NOT NULL,
                choice_d TEXT    NOT NULL,
                correct  INTEGER NOT NULL CHECK (correct BETWEEN 0 AND 3)
            )""";

    private static final String CREATE_SCORES = """
            CREATE TABLE IF NOT EXISTS scores (
                id        INTEGER PRIMARY KEY AUTOINCREMENT,
                player    TEXT    NOT NULL,
                score     INTEGER NOT NULL,
                played_at TEXT    NOT NULL DEFAULT (datetime('now'))
            )""";

    private final String url;

    public Database(String filePath) {
        this.url = "jdbc:sqlite:" + filePath;
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public void initialize() {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_QUESTIONS);
            statement.execute(CREATE_SCORES);
        } catch (SQLException e) {
            throw new RepositoryException("Cannot initialize database " + url, e);
        }
        new SqliteQuestionRepository(this).seedIfEmpty(QuestionSeed.defaults());
    }
}
