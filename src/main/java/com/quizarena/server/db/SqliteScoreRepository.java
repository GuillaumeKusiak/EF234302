package com.quizarena.server.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteScoreRepository implements ScoreRepository {

    private static final String INSERT = "INSERT INTO scores (player, score) VALUES (?, ?)";
    private static final String SELECT_TOP =
            "SELECT player, score FROM scores ORDER BY score DESC, played_at ASC, id ASC LIMIT ?";

    private final Database database;

    public SqliteScoreRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(String player, int score) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, player);
            statement.setInt(2, score);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save score of " + player, e);
        }
    }

    @Override
    public List<ScoreEntry> findTop(int limit) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_TOP)) {
            statement.setInt(1, limit);
            try (ResultSet rows = statement.executeQuery()) {
                List<ScoreEntry> top = new ArrayList<>();
                while (rows.next()) {
                    top.add(new ScoreEntry(rows.getString("player"), rows.getInt("score")));
                }
                return top;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot load top scores", e);
        }
    }
}
