package com.quizarena.server;

import com.quizarena.common.Protocol;

public record GameSettings(int questionCount, int questionSeconds, long pauseMillis, int minPlayers, int maxPlayers) {

    public static GameSettings defaults() {
        return new GameSettings(5, 15, 3_000, Protocol.MIN_PLAYERS, 10);
    }
}
