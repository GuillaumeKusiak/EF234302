package com.quizarena.client;

import com.quizarena.common.Message;

public interface ConnectionListener {

    void onMessage(Message message);

    void onDisconnected(String reason);
}
