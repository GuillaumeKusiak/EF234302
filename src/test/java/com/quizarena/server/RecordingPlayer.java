package com.quizarena.server;

import com.quizarena.common.Message;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class RecordingPlayer implements PlayerConnection {

    private final BlockingQueue<String> inbox = new LinkedBlockingQueue<>();

    @Override
    public void send(String message) {
        inbox.add(message);
    }

    public Message await(String type, long timeoutMillis) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < deadline) {
            String line = inbox.poll(deadline - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
            if (line != null && Message.parse(line).type().equals(type)) {
                return Message.parse(line);
            }
        }
        throw new AssertionError("Did not receive " + type);
    }
}
