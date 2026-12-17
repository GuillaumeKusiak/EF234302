package com.quizarena.common;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class Message {

    private static final Pattern SPLIT = Pattern.compile(Pattern.quote(Protocol.SEPARATOR));

    private final String type;
    private final List<String> fields;

    private Message(String type, List<String> fields) {
        this.type = type;
        this.fields = List.copyOf(fields);
    }

    public static Message of(String type, Object... fields) {
        List<String> values = new ArrayList<>();
        for (Object field : fields) {
            values.add(clean(String.valueOf(field)));
        }
        return new Message(type, values);
    }

    public static Message parse(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Empty message");
        }
        String[] parts = SPLIT.split(line.trim(), -1);
        return new Message(parts[0].toUpperCase(), Arrays.asList(parts).subList(1, parts.length));
    }

    public String type() {
        return type;
    }

    public int size() {
        return fields.size();
    }

    public String field(int index) {
        if (index < 0 || index >= fields.size()) {
            throw new IllegalArgumentException("Missing field " + index + " in " + type);
        }
        return fields.get(index);
    }

    public int intField(int index) {
        try {
            return Integer.parseInt(field(index));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Field " + index + " of " + type + " is not a number");
        }
    }

    public String encode() {
        if (fields.isEmpty()) {
            return type;
        }
        return type + Protocol.SEPARATOR + String.join(Protocol.SEPARATOR, fields);
    }

    public static String encodeScores(Map<String, Integer> scores) {
        List<String> pairs = new ArrayList<>();
        scores.forEach((name, score) -> pairs.add(name + Protocol.PAIR_SEPARATOR + score));
        return String.join(Protocol.LIST_SEPARATOR, pairs);
    }

    public static Map<String, Integer> decodeScores(String value) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        for (String pair : decodeList(value)) {
            int split = pair.lastIndexOf(Protocol.PAIR_SEPARATOR);
            if (split > 0) {
                scores.put(pair.substring(0, split), Integer.parseInt(pair.substring(split + 1)));
            }
        }
        return scores;
    }

    public static List<String> decodeList(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.asList(value.split(Protocol.LIST_SEPARATOR));
    }

    private static String clean(String value) {
        return value.replace(Protocol.SEPARATOR, "/").replace("\n", " ").replace("\r", " ");
    }

    @Override
    public String toString() {
        return encode();
    }
}
