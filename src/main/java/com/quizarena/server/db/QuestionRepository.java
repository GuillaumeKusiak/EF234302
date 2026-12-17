package com.quizarena.server.db;

import com.quizarena.common.Question;

import java.util.List;

public interface QuestionRepository {

    List<Question> findRandom(int count);

    int count();
}
