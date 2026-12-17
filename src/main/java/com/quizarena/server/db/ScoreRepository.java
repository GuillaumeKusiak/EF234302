package com.quizarena.server.db;

import java.util.List;

public interface ScoreRepository {

    void save(String player, int score);

    List<ScoreEntry> findTop(int limit);
}
