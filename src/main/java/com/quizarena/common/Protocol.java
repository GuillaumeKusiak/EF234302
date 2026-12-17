package com.quizarena.common;

public final class Protocol {

    public static final int DEFAULT_PORT = 5555;
    public static final String SEPARATOR = "|";
    public static final String LIST_SEPARATOR = ",";
    public static final String PAIR_SEPARATOR = ":";

    public static final int MIN_PLAYERS = 2;
    public static final int PING_INTERVAL_MS = 3_000;
    public static final int READ_TIMEOUT_MS = 10_000;

    // Client -> Server
    public static final String LOGIN = "LOGIN";
    public static final String START = "START";
    public static final String ANSWER = "ANSWER";
    public static final String PING = "PING";
    public static final String QUIT = "QUIT";

    // Server -> Client
    public static final String WELCOME = "WELCOME";
    public static final String ERROR = "ERROR";
    public static final String INFO = "INFO";
    public static final String PLAYERS = "PLAYERS";
    public static final String GAME_START = "GAME_START";
    public static final String QUESTION = "QUESTION";
    public static final String REVEAL = "REVEAL";
    public static final String SCORES = "SCORES";
    public static final String END = "END";
    public static final String LEFT = "LEFT";
    public static final String PONG = "PONG";
    public static final String SHUTDOWN = "SHUTDOWN";

    // Error codes
    public static final String ERR_INVALID_NAME = "INVALID_NAME";
    public static final String ERR_NAME_TAKEN = "NAME_TAKEN";
    public static final String ERR_GAME_IN_PROGRESS = "GAME_IN_PROGRESS";
    public static final String ERR_SERVER_FULL = "SERVER_FULL";
    public static final String ERR_NOT_ENOUGH_PLAYERS = "NOT_ENOUGH_PLAYERS";
    public static final String ERR_NOT_LOGGED_IN = "NOT_LOGGED_IN";
    public static final String ERR_ALREADY_LOGGED_IN = "ALREADY_LOGGED_IN";
    public static final String ERR_UNKNOWN_COMMAND = "UNKNOWN_COMMAND";
    public static final String ERR_NO_QUESTIONS = "NO_QUESTIONS";

    private Protocol() {
    }
}
