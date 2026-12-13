package com.chronicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Log {

    public static void show() throws IOException {

        Path headPath = Path.of(".chronicle", "HEAD");

        if (!Files.exists(headPath)) {
            System.out.println("No Chronicle repository found!");
            return;
        }

        String currentCommit = Files.readString(headPath).trim();

        if (currentCommit.isEmpty()) {
            System.out.println("No commits yet!");
            return;
        }
        while (currentCommit != null && !currentCommit.isEmpty()) {

    Path commitPath = Path.of(
            ".chronicle", "commits", currentCommit
    );

    if (!Files.exists(commitPath)) {
        System.out.println("Commit data not found!");
        break;
    }

    List<String> lines = Files.readAllLines(commitPath);

    String id = "";
    String message = "";
    String parent = "";

    for (String line : lines) {

        if (line.startsWith("id=")) {
            id = line.substring(3);
        }

        else if (line.startsWith("message=")) {
            message = line.substring(8);
        }

        else if (line.startsWith("parent=")) {
            parent = line.substring(7);
        }
    }

    System.out.println("Commit: " + id);
    System.out.println("Message: " + message);
    System.out.println("Parent: " +
            (parent.isEmpty() ? "none" : parent));

    System.out.println();

    currentCommit = parent.isEmpty() ? null : parent;
}
    }
}