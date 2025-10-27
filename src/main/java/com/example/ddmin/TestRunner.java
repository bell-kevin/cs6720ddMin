package com.example.ddmin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Executes a Maven command and captures the output.
 */
public class TestRunner {
    private final Path workingDirectory;
    private final List<String> command;

    public TestRunner(Path workingDirectory, List<String> command) {
        this.workingDirectory = workingDirectory;
        this.command = new ArrayList<>(command);
    }

    public TestOutcome run() throws IOException, InterruptedException {
        System.out.println("Executing command: " + String.join(" ", command));
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(workingDirectory.toFile());
        builder.redirectErrorStream(true);
        Process process = builder.start();
        StringBuilder outputBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                outputBuilder.append(line).append(System.lineSeparator());
            }
        }
        int exitCode = process.waitFor();
        System.out.println("Command finished with exit code " + exitCode);
        return new TestOutcome(exitCode, outputBuilder.toString());
    }
}
