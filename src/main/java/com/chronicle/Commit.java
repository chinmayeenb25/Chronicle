package com.chronicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

public class Commit {

    private String id;
    private String message;
    private String parent;
    private Map<String, String> files;
    public Commit(String message, String parent,
              Map<String, String> files)
        throws java.security.NoSuchAlgorithmException {

    this.message = message;
    this.parent = parent;
    this.files = files;

    String commitData = message + parent + files.toString();

    this.id = Hashing.calculateHash(commitData);
}
public void save() throws IOException {

    Path commitPath = Path.of(".chronicle", "commits", id);

    StringBuilder content = new StringBuilder();

    content.append("id=").append(id).append("\n");
    content.append("message=").append(message).append("\n");
    content.append("parent=").append(parent == null ? "" : parent).append("\n");

    content.append("files:\n");

    for (Map.Entry<String, String> entry : files.entrySet()) {

        content.append(entry.getKey())
                .append("\t")
                .append(entry.getValue())
                .append("\n");
    }

    Files.writeString(commitPath, content.toString());

    Path headPath = Path.of(".chronicle", "HEAD");

    Files.writeString(headPath, id);
}
public String getId() {
    return id;
}

}