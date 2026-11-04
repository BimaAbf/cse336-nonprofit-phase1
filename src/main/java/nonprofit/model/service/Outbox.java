package nonprofit.model.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Where the simulated channels "send" messages: one line per message in data/outbox.txt plus a
 * line printed in the console. Nothing leaves the computer.
 */
public class Outbox {

    private final Path file;

    public Outbox(Path file) {
        this.file = file;
    }

    public synchronized void write(String channel, String to, Map<String, String> fields) {
        String line = "[" + LocalDateTime.now().withNano(0) + "] " + channel + " -> " + to + " | "
                + fields.entrySet().stream()
                        .map(e -> e.getKey() + "=" + e.getValue().replace("\n", "\\n"))
                        .collect(Collectors.joining(" | "));
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write the outbox " + file, e);
        }
        System.out.println("[OUTBOX] " + channel + " -> " + to);
    }

    /** The last lines, newest first. */
    public synchronized List<String> tail(int limit) {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(file, StandardCharsets.UTF_8));
            Collections.reverse(lines);
            return lines.subList(0, Math.min(limit, lines.size()));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the outbox " + file, e);
        }
    }
}
