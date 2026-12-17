package com.quizarena.server.db;

import com.quizarena.common.Question;

import java.util.List;

final class QuestionSeed {

    private QuestionSeed() {
    }

    static List<Question> defaults() {
        return List.of(
                q("Which keyword is used to inherit a class in Java?", 1, "implements", "extends", "inherits", "super"),
                q("Which OOP principle hides internal state behind methods?", 0, "Encapsulation", "Inheritance", "Polymorphism", "Abstraction"),
                q("What is the default value of an int field in Java?", 2, "null", "undefined", "0", "-1"),
                q("Which class is used by a server to accept TCP connections?", 3, "Socket", "DatagramSocket", "URLConnection", "ServerSocket"),
                q("Which method starts a new thread?", 1, "run()", "start()", "execute()", "launch()"),
                q("What does JDBC stand for?", 0, "Java Database Connectivity", "Java Data Binary Code", "Joint Database Control", "Java Driver Base Class"),
                q("Which collection does NOT allow duplicate elements?", 2, "ArrayList", "LinkedList", "HashSet", "Vector"),
                q("Which keyword prevents a method from being overridden?", 3, "static", "private", "const", "final"),
                q("What is the size of a Java char?", 1, "8 bits", "16 bits", "32 bits", "64 bits"),
                q("Which Swing layout shows one panel at a time?", 0, "CardLayout", "FlowLayout", "GridLayout", "BorderLayout"),
                q("Which exception is thrown when a server is unreachable?", 2, "NullPointerException", "ArithmeticException", "ConnectException", "ClassCastException"),
                q("Which keyword makes a method thread-safe with a lock?", 1, "volatile", "synchronized", "transient", "atomic"),
                q("An interface method without body is implicitly...", 3, "static", "final", "private", "abstract"),
                q("Which of these is NOT a Java primitive type?", 0, "String", "boolean", "double", "byte"),
                q("Which design pattern ensures only one instance of a class?", 2, "Factory", "Observer", "Singleton", "Adapter"));
    }

    private static Question q(String text, int correct, String a, String b, String c, String d) {
        return new Question(0, text, List.of(a, b, c, d), correct);
    }
}
