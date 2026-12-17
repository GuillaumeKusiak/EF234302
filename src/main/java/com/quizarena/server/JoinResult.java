package com.quizarena.server;

import com.quizarena.common.Protocol;

public enum JoinResult {
    OK(null),
    INVALID_NAME(Protocol.ERR_INVALID_NAME),
    NAME_TAKEN(Protocol.ERR_NAME_TAKEN),
    GAME_IN_PROGRESS(Protocol.ERR_GAME_IN_PROGRESS),
    SERVER_FULL(Protocol.ERR_SERVER_FULL);

    private final String errorCode;

    JoinResult(String errorCode) {
        this.errorCode = errorCode;
    }

    public String errorCode() {
        return errorCode;
    }
}
