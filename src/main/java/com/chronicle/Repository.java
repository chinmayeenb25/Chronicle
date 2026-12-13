package com.chronicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.security.NoSuchAlgorithmException;

public class Repository {

    public static void init() throws IOException {

        Path repository = Path.of(".chronicle");

        if (Files.exists(repository)) {
            System.out.println("Chronicle repository already exists!");
            return;
        }

        Files.createDirectories(repository.resolve("objects"));
        Files.createDirectories(repository.resolve("commits"));

        Files.createFile(repository.resolve("index"));
        Files.createFile(repository.resolve("HEAD"));

        System.out.println("Chronicle repository initialized!");
    }
    public static void commit(String message)
        throws IOException, NoSuchAlgorithmException {

    Index index = new Index();

    index.load();

    Map<String, String> files = index.getEntries();

    if (files.isEmpty()) {
        System.out.println("Nothing to commit!");
        return;
    }

    Path headPath = Path.of(".chronicle", "HEAD");

    String parent = null;

    if (Files.exists(headPath)) {
        String head = Files.readString(headPath).trim();

        if (!head.isEmpty()) {
            parent = head;
        }
    }

    Commit commit = new Commit(message, parent, files);

    commit.save();

    System.out.println("Commit created successfully!");
    System.out.println("Commit ID: " + commit.getId());
}
}