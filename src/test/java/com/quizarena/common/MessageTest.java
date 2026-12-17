package com.quizarena.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageTest {

    @Test
    void messageCanBeEncodedAndParsed() {
        String line = Message.of(Protocol.ANSWER, 3, 1).encode();
        assertEquals("ANSWER|3|1", line);

        Message parsed = Message.parse(line);
        assertEquals(Protocol.ANSWER, parsed.type());
        assertEquals(3, parsed.intField(0));
        assertEquals(1, parsed.intField(1));
    }
}
