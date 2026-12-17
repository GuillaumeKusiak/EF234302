package com.quizarena;

import com.quizarena.client.QuizClient;
import com.quizarena.server.QuizServer;

import java.util.Arrays;

public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0].toLowerCase() : "client";
        String[] rest = args.length > 0 ? Arrays.copyOfRange(args, 1, args.length) : args;

        switch (mode) {
            case "server" -> QuizServer.main(rest);
            case "client" -> QuizClient.main(rest);
            default -> System.out.println("Usage: java -jar quizarena.jar [server [port] [dbFile] | client]");
        }
    }
}
