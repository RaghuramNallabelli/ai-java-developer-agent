
package com.agent.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RepositoryReaderTool {

    private static final Logger log =
            LoggerFactory.getLogger(RepositoryReaderTool.class);

    private final Path repositoryRoot;

    public RepositoryReaderTool(
            @Value("${agent.repository.root}") String root)
            throws IOException {

        this.repositoryRoot = Path.of(root).toRealPath();

        if (!Files.isDirectory(repositoryRoot)) {
            throw new IllegalArgumentException(
                    "Repository root is not a directory: " + root);
        }

        log.info("Repository root configured: {}", repositoryRoot);
    }

    @Tool(description = "List allowed source and configuration files in the configured Java repository. Returns relative file paths.")
    public String listFiles() {

        long start = System.currentTimeMillis();

        log.info(">>> TOOL INVOKED: listFiles()");

        try (Stream<Path> paths = Files.walk(repositoryRoot)) {

            List<String> files = paths
                    .filter(path -> !path.equals(repositoryRoot))
                    .filter(this::isNotIgnored)
                    .filter(Files::isRegularFile)
                    .filter(this::isAllowed)
                    .filter(this::isInsideRepository)
                    .limit(200)
                    .map(repositoryRoot::relativize)
                    .map(Path::toString)
                    .toList();

            log.info(">>> TOOL COMPLETED: listFiles() | Files: {} | Time: {} ms",
                    files.size(),
                    System.currentTimeMillis() - start);

            return String.join("\n", files);

        } catch (IOException e) {

            log.error("Repository scanning failed", e);

            return "Unable to list files: " + e.getMessage();
        }
    }

@Tool(description = "Search the entire configured repository for an exact filename. Returns all matching relative paths or NOT FOUND.")
public String findFileByName(
        @ToolParam(description = "Exact filename, for example Employee.java")
        String fileName) {

    System.out.println(">>> TOOL INVOKED: findFileByName()");

    try (Stream<Path> paths = Files.walk(repositoryRoot)) {

        List<String> matches = paths
                .filter(Files::isRegularFile)
                .filter(this::isInsideRepository)
                .filter(path -> path.getFileName()
                        .toString().equalsIgnoreCase(fileName))
                .map(repositoryRoot::relativize)
                .map(Path::toString)
                .toList();

        System.out.println(
                ">>> TOOL COMPLETED: findFileByName()"
        );

        if (matches.isEmpty()) {
            return "NOT FOUND: " + fileName;
        }

        return String.join("\n", matches);

    } catch (IOException e) {
        return "SEARCH FAILED: " + e.getMessage();
    }
}


    @Tool(description = "Read a specific allowed file using its relative path inside the configured Java repository.")
    public String readFile(
            @ToolParam(description = "Relative file path, for example pom.xml or src/main/java/com/example/Controller.java")
            String filePath) {

        long start = System.currentTimeMillis();

        log.info(">>> TOOL INVOKED: readFile() | File: {}", filePath);

        try {

            Path file = repositoryRoot.resolve(filePath).normalize();

            if (!file.startsWith(repositoryRoot)) {
                return "Access denied: invalid file path";
            }

            if (!Files.isRegularFile(file) || !isAllowed(file)) {
                return "File not found or file type is not allowed: " + filePath;
            }

            // Resolve symbolic links and verify the actual file location.
            Path realFile = file.toRealPath();

            if (!realFile.startsWith(repositoryRoot)) {
                return "Access denied: file is outside repository";
            }

            long size = Files.size(realFile);

            if (size > 100_000) {
                return "File is too large to read: " + filePath;
            }

            String content = Files.readString(realFile);

            log.info(">>> TOOL COMPLETED: readFile() | File: {} | Time: {} ms",
                    filePath,
                    System.currentTimeMillis() - start);

            return content;

        } catch (IOException e) {

            log.error("Unable to read file: {}", filePath, e);

            return "Unable to read file: " + e.getMessage();
        }
    }

    private boolean isAllowed(Path path) {

        String name = path.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        return name.endsWith(".java")
                || name.endsWith(".xml")
                || name.endsWith(".properties")
                || name.endsWith(".yml")
                || name.endsWith(".yaml")
                || name.endsWith(".gradle")
                || name.endsWith(".sql");
    }

    private boolean isInsideRepository(Path path) {

        try {
            return path.toRealPath().startsWith(repositoryRoot);
        } catch (IOException e) {
            return false;
        }
    }

    private boolean isNotIgnored(Path path) {

        Path relative = repositoryRoot.relativize(path);

        for (Path part : relative) {

            String folder = part.toString();

            if (folder.equals("target")
                    || folder.equals("build")
                    || folder.equals(".git")
                    || folder.equals("node_modules")) {
                return false;
            }
        }

        return true;
    }
}
