package com.chronicle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;

public class Blob {

    public static String store(String content)
            throws NoSuchAlgorithmException, IOException {

        String hash = Hashing.calculateHash(content);

        Path objectPath = Path.of(".chronicle", "objects", hash);

        if (!Files.exists(objectPath)) {
            Files.writeString(objectPath, content, StandardCharsets.UTF_8);
        }

        return hash;
    }
}