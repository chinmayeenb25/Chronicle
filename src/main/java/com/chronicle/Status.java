
package com.chronicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.LinkedHashMap;
import java.security.NoSuchAlgorithmException;

public class Status {

    public static void show()
            throws IOException, NoSuchAlgorithmException {

        Index index = new Index();
        index.load();

        Map<String, String> stagedFiles = index.getEntries();

        // Read HEAD
        Path headPath = Path.of(".chronicle", "HEAD");
        String latestCommit = "";

        if (Files.exists(headPath)) {
            latestCommit = Files.readString(headPath).trim();
        }

        // Load committed files
        Map<String, String> committedFiles = new LinkedHashMap<>();

        if (!latestCommit.isEmpty()) {

            Path commitPath = Path.of(
                    ".chronicle", "commits", latestCommit
            );

            if (Files.exists(commitPath)) {

                for (String line : Files.readAllLines(commitPath)) {

                    if (line.contains("\t")) {

                        String[] parts = line.split("\t");

                        if (parts.length == 2) {
                            committedFiles.put(parts[0], parts[1]);
                        }
                    }
                }
            }
        }

        // Detect staged additions and modifications
        System.out.println("Changes staged:");

        boolean hasStagedChanges = false;

        for (Map.Entry<String, String> entry : stagedFiles.entrySet()) {

            String filename = entry.getKey();
            String stagedHash = entry.getValue();

            if (!committedFiles.containsKey(filename)) {
                System.out.println("New file: " + filename);
                hasStagedChanges = true;
            }

            else if (!committedFiles.get(filename).equals(stagedHash)) {
                System.out.println("Modified: " + filename);
                hasStagedChanges = true;
            }
        }

        // Detect staged deletions
        for (String filename : committedFiles.keySet()) {

            if (!stagedFiles.containsKey(filename)) {
                System.out.println("Deleted from staging: " + filename);
                hasStagedChanges = true;
            }
        }

        if (!hasStagedChanges) {
            System.out.println("None");
        }

        // Detect unstaged modifications and deletions
        System.out.println("\nChanges not staged:");

        boolean hasUnstagedChanges = false;

        for (Map.Entry<String, String> entry : stagedFiles.entrySet()) {

            String filename = entry.getKey();
            String stagedHash = entry.getValue();

            Path filePath = Path.of(filename);

            if (!Files.exists(filePath)) {
                System.out.println("Deleted: " + filename);
                hasUnstagedChanges = true;
                continue;
            }

            String currentContent = Files.readString(filePath);
            String currentHash = Hashing.calculateHash(currentContent);

            if (!currentHash.equals(stagedHash)) {
                System.out.println("Modified: " + filename);
                hasUnstagedChanges = true;
            }
        }

        if (!hasUnstagedChanges) {
            System.out.println("None");
        }
    }
}
