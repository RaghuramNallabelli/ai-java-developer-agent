
package com.agent.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CodeGeneratorTool {

    private static final Logger log =
            LoggerFactory.getLogger(CodeGeneratorTool.class);

    private final Path repositoryRoot;

    public CodeGeneratorTool(
            @Value("${agent.repository.root}") String root)
            throws IOException {

        this.repositoryRoot = Path.of(root).toRealPath();

        if (!Files.isDirectory(repositoryRoot)) {
            throw new IllegalArgumentException(
                    "Invalid repository directory: " + root);
        }

        log.info("CodeGeneratorTool initialized. Repository: {}",
                repositoryRoot);
    }

    @Tool(description = """
            Create a new Java source file in the configured repository.
            Use a repository-relative path such as
            src/main/java/com/mruttika/entity/Employee.java.
            Provide the complete Java source code.
            Existing files must never be overwritten.
            """)
    public String writeFile(

            @ToolParam(description =
                    "Relative Java file path, including filename")
            String filePath,

            @ToolParam(description =
                    "Complete Java source code")
            String content) {
    	log.info(">>> TOOL INVOKED: writeFile()");
    	log.info("Requested file: {}", filePath);
    	log.info("Content received: {}",
    	        content == null ? "NULL" : content.length() + " characters");

    	if (filePath == null || filePath.isBlank()) {
    	    return "FAILED: filePath argument is missing";
    	}

    	if (content == null || content.isBlank()) {
    	    return "FAILED: content argument is missing";
    	}

        try {

            // Validate input
            if (filePath == null || filePath.isBlank()) {
                return "FAILED: File path cannot be empty";
            }

            if (content == null || content.isBlank()) {
                return "FAILED: Java source code cannot be empty";
            }

            if (content.length() > 50_000) {
                return "FAILED: Generated code exceeds size limit";
            }

            // Resolve repository root
            Path root = repositoryRoot.toRealPath();

            // Resolve requested file
            Path target = root.resolve(filePath).normalize();

            // Prevent directory traversal
            if (!target.startsWith(root)) {
                return "FAILED: Access denied. Invalid file path";
            }

            // Allow only Java files
            if (!target.getFileName()
                    .toString().endsWith(".java")) {
                return "FAILED: Only Java files are allowed";
            }

            // Check existing file
            if (Files.exists(target)) {
                return "NOT CREATED: File already exists: " + filePath;
            }

            // Create parent directories
            Path parent = target.getParent();

            Files.createDirectories(parent);

            // Prevent symbolic-link directory traversal
            Path realParent = parent.toRealPath();

            if (!realParent.startsWith(root)) {
                return "FAILED: Directory outside repository";
            }

            // Atomically create without overwriting
            Files.writeString(
                    target,
                    content,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );

            // Verify actual file creation
            if (!Files.isRegularFile(target)
                    || Files.size(target) == 0) {

                return "FAILED: File creation verification failed";
            }

            String relativePath = root.relativize(target).toString();

            log.info(">>> TOOL COMPLETED: writeFile()");
            log.info("Created file: {}", relativePath);

            return "SUCCESS: File created and verified at: "
                    + relativePath;

        } catch (java.nio.file.FileAlreadyExistsException e) {

            return "NOT CREATED: File already exists: " + filePath;

        } catch (IOException e) {

            log.error("File creation failed: {}", filePath, e);

            return "FAILED: " + e.getMessage();
        }
    }
}
