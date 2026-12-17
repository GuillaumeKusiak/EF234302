package com.quizarena.server.db;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqliteRepositoryTest {

    @TempDir
    Path tempDir;

    private Database database;

    @BeforeEach
    void setUp() {
        database = new Database(tempDir.resolve("test.db").toString());
        database.initialize();
    }

    @Test
    void databaseProvidesRandomQuestions() {
        assertEquals(5, new SqliteQuestionRepository(database).findRandom(5).size());
    }

    @Test
    void topScoresAreSortedFromBestToWorst() {
        SqliteScoreRepository scores = new SqliteScoreRepository(database);
        scores.save("alice", 3);
        scores.save("bob", 5);
        scores.save("carol", 1);

        assertEquals(List.of(new ScoreEntry("bob", 5), new ScoreEntry("alice", 3), new ScoreEntry("carol", 1)),
                scores.findTop(5));
    }
}
