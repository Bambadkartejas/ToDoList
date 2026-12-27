package com.todolist.storage;

import com.todolist.model.Task;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Zero-dependency JSON file implementation of {@link TaskRepository}.
 * Stores tasks in an easy-to-read JSON file using atomic writes.
 */
public class JsonTaskRepository implements TaskRepository {

    private final Path filePath;
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public JsonTaskRepository(Path filePath) {
        this.filePath = filePath;
        load();
    }

    @Override
    public synchronized List<Task> findAll() {
        List<Task> result = new ArrayList<>(tasks.size());
        for (Task task : tasks) {
            result.add(task.copy());
        }
        return result;
    }

    @Override
    public synchronized Optional<Task> findById(int id) {
        return tasks.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .map(Task::copy);
    }

    @Override
    public synchronized Task save(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }
        Task copy = task.copy();
        if (copy.getId() <= 0) {
            copy.setId(nextId++);
            tasks.add(copy);
        } else {
            int index = -1;
            for (int i = 0; i < tasks.size(); i++) {
                if (tasks.get(i).getId() == copy.getId()) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                tasks.set(index, copy);
            } else {
                tasks.add(copy);
                if (copy.getId() >= nextId) {
                    nextId = copy.getId() + 1;
                }
            }
        }
        persist();
        return copy.copy();
    }

    @Override
    public synchronized boolean deleteById(int id) {
        boolean removed = tasks.removeIf(t -> t.getId() == id);
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public synchronized void clearAll() {
        tasks.clear();
        nextId = 1;
        persist();
    }

    private void load() {
        tasks.clear();
        nextId = 1;
        if (!Files.exists(filePath)) {
            return;
        }
        try {
            String raw = Files.readString(filePath, StandardCharsets.UTF_8).trim();
            if (raw.isEmpty()) {
                return;
            }
            List<Map<String, String>> objects = parseJsonArray(raw);
            for (Map<String, String> obj : objects) {
                Task task = new Task();
                int id = parseInt(obj.get("id"), 0);
                if (id <= 0) {
                    id = nextId;
                }
                task.setId(id);
                if (id >= nextId) {
                    nextId = id + 1;
                }
                task.setTitle(obj.getOrDefault("title", ""));
                task.setDescription(obj.getOrDefault("description", ""));
                task.setEvent(obj.getOrDefault("event", ""));
                task.setComplete(Boolean.parseBoolean(obj.getOrDefault("complete", "false")));
                task.setReminder10MinSent(Boolean.parseBoolean(obj.getOrDefault("reminder10MinSent", "false")));
                task.setAlarmSent(Boolean.parseBoolean(obj.getOrDefault("alarmSent", "false")));

                String dateStr = obj.get("date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    task.setDate(LocalDate.parse(dateStr));
                }
                String timeStr = obj.get("time");
                if (timeStr != null && !timeStr.isEmpty()) {
                    task.setTime(LocalTime.parse(timeStr));
                }
                tasks.add(task);
            }
        } catch (Exception ex) {
            System.err.println("Failed to load tasks from " + filePath + ": " + ex.getMessage());
        }
    }

    private void persist() {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String json = serializeTasks(tasks);
            Path temp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
            Files.writeString(temp, json, StandardCharsets.UTF_8);
            try {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save tasks to " + filePath, ex);
        }
    }

    private static String serializeTasks(List<Task> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < list.size(); i++) {
            Task t = list.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(t.getId()).append(",\n");
            sb.append("    \"title\": \"").append(escape(t.getTitle())).append("\",\n");
            sb.append("    \"description\": \"").append(escape(t.getDescription())).append("\",\n");
            sb.append("    \"date\": \"").append(t.getDate()).append("\",\n");
            sb.append("    \"time\": \"").append(t.getTime()).append("\",\n");
            sb.append("    \"event\": \"").append(escape(t.getEvent())).append("\",\n");
            sb.append("    \"complete\": ").append(t.isComplete()).append(",\n");
            sb.append("    \"reminder10MinSent\": ").append(t.isReminder10MinSent()).append(",\n");
            sb.append("    \"alarmSent\": ").append(t.isAlarmSent()).append("\n");
            sb.append("  }");
            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]\n");
        return sb.toString();
    }

    private static String escape(String value) {
        if (value == null) return "";
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    private static int parseInt(String value, int fallback) {
        if (value == null) return fallback;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    // Minimal strict recursive-descent parser for an array of flat JSON objects.
    private static List<Map<String, String>> parseJsonArray(String src) {
        JsonParser parser = new JsonParser(src);
        return parser.parseArray();
    }

    private static final class JsonParser {
        private final String s;
        private int pos;

        JsonParser(String s) {
            this.s = s;
        }

        List<Map<String, String>> parseArray() {
            List<Map<String, String>> result = new ArrayList<>();
            skipWhitespace();
            expect('[');
            skipWhitespace();
            if (peek() == ']') {
                pos++;
                return result;
            }
            while (true) {
                skipWhitespace();
                result.add(parseObject());
                skipWhitespace();
                char c = peek();
                if (c == ',') {
                    pos++;
                } else if (c == ']') {
                    pos++;
                    break;
                } else {
                    throw new IllegalArgumentException("Expected ',' or ']' at position " + pos);
                }
            }
            return result;
        }

        Map<String, String> parseObject() {
            Map<String, String> map = new LinkedHashMap<>();
            skipWhitespace();
            expect('{');
            skipWhitespace();
            if (peek() == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                String value = parseValue();
                map.put(key, value);
                skipWhitespace();
                char c = peek();
                if (c == ',') {
                    pos++;
                } else if (c == '}') {
                    pos++;
                    break;
                } else {
                    throw new IllegalArgumentException("Expected ',' or '}' at position " + pos);
                }
            }
            return map;
        }

        String parseValue() {
            char c = peek();
            if (c == '"') {
                return parseString();
            }
            int start = pos;
            while (pos < s.length()) {
                char ch = s.charAt(pos);
                if (ch == ',' || ch == '}' || ch == ']' || Character.isWhitespace(ch)) {
                    break;
                }
                pos++;
            }
            String token = s.substring(start, pos);
            return "null".equals(token) ? "" : token;
        }

        String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= s.length()) {
                        throw new IllegalArgumentException("Unterminated escape at position " + pos);
                    }
                    char esc = s.charAt(pos++);
                    switch (esc) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 > s.length()) {
                                throw new IllegalArgumentException("Invalid unicode escape at position " + pos);
                            }
                            String hex = s.substring(pos, pos + 4);
                            sb.append((char) Integer.parseInt(hex, 16));
                            pos += 4;
                        }
                        default -> sb.append(esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated string");
        }

        void skipWhitespace() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        char peek() {
            if (pos >= s.length()) {
                throw new IllegalArgumentException("Unexpected end of JSON");
            }
            return s.charAt(pos);
        }

        void expect(char expected) {
            char actual = peek();
            if (actual != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "' but found '" + actual + "' at position " + pos);
            }
            pos++;
        }
    }
}
