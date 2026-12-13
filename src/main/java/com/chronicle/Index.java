package com.chronicle;
import java.security.NoSuchAlgorithmException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Index {

    private static final Path INDEX_PATH =
            Path.of(".chronicle", "index");
    public void save() throws IOException {

    StringBuilder content = new StringBuilder();

    for (Map.Entry<String, String> entry : entries.entrySet()) {

        content.append(entry.getKey())
                .append("\t")
                .append(entry.getValue())
                .append("\n");
    }

    Files.writeString(INDEX_PATH, content.toString());
}
    public void add(String filename) throws IOException, NoSuchAlgorithmException {

    Path filePath = Path.of(filename);

    if (!Files.exists(filePath)) {
        System.out.println("File does not exist!");
        return;
    }

    String content = Files.readString(filePath);

    String hash = Blob.store(content);

    entries.put(filename, hash);

    save();

    System.out.println("File staged: " + filename);
}
    public void load() throws IOException {

    if (!Files.exists(INDEX_PATH)) {
        return;
    }

    for (String line : Files.readAllLines(INDEX_PATH)) {

        String[] parts = line.split("\t");

        if (parts.length == 2) {
            entries.put(parts[0], parts[1]);
        }
    }
}
public void display() {

    if (entries.isEmpty()) {
        System.out.println("No files staged.");
        return;
    }

    System.out.println("Staged files:");

    for (Map.Entry<String, String> entry : entries.entrySet()) {

        System.out.println(entry.getKey() + " -> " + entry.getValue());
    }
}
public Map<String, String> getEntries() {
    return new LinkedHashMap<>(entries);
}

    private Map<String, String> entries = new LinkedHashMap<>();

}