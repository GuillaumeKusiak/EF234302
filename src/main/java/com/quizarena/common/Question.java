package com.quizarena.common;

import java.util.List;

public record Question(int id, String text, List<String> choices, int correctIndex) {

    public static final int CHOICE_COUNT = 4;

    public Question {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text is empty");
        }
        if (choices == null || choices.size() != CHOICE_COUNT) {
            throw new IllegalArgumentException("A question needs exactly " + CHOICE_COUNT + " choices");
        }
        if (correctIndex < 0 || correctIndex >= CHOICE_COUNT) {
            throw new IllegalArgumentException("Correct index out of range: " + correctIndex);
        }
        choices = List.copyOf(choices);
    }

    public boolean isCorrect(int choice) {
        return choice == correctIndex;
    }
}
