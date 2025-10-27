package com.example.ddmin;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Command line entry point that wires the ddmin reducer together.
 *
 * Usage:
 * mvn -q -Dexec.args="<testFile> <className> <methodName> -- mvn -Dtest=Class#method test" exec:java
 */
public final class TestReducerApplication {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage: <testFile> <className> <methodName> [--outputDir <dir>] -- <maven command...>");
            return;
        }

        Arguments parsed = parseArguments(args);
        if (parsed == null) {
            return;
        }

        TestRunner runner = new TestRunner(parsed.projectRoot, parsed.command);
        DdminTestReducer reducer = new DdminTestReducer(parsed.projectRoot, parsed.testFile, parsed.className, parsed.methodName, runner);
        reducer.reduce(parsed.outputDirectory);
    }

    private static Arguments parseArguments(String[] args) {
        List<String> tokens = new ArrayList<>(Arrays.asList(args));
        int separatorIndex = tokens.indexOf("--");
        if (separatorIndex < 0) {
            System.err.println("Missing -- separator between reducer arguments and the Maven command");
            return null;
        }
        List<String> reducerArgs = tokens.subList(0, separatorIndex);
        List<String> commandArgs = tokens.subList(separatorIndex + 1, tokens.size());
        if (commandArgs.isEmpty()) {
            System.err.println("Maven command must be provided after --");
            return null;
        }

        Path projectRoot = Paths.get(".").toAbsolutePath().normalize();
        Path testFile = null;
        String className = null;
        String methodName = null;
        Path outputDir = projectRoot.resolve("simplified-tests");

        for (int i = 0; i < reducerArgs.size(); i++) {
            String token = reducerArgs.get(i);
            switch (token) {
                case "--outputDir":
                    if (i + 1 >= reducerArgs.size()) {
                        System.err.println("--outputDir requires a path");
                        return null;
                    }
                    outputDir = projectRoot.resolve(reducerArgs.get(++i));
                    break;
                default:
                    if (testFile == null) {
                        testFile = projectRoot.resolve(token);
                    } else if (className == null) {
                        className = token;
                    } else if (methodName == null) {
                        methodName = token;
                    } else {
                        System.err.println("Unexpected argument: " + token);
                        return null;
                    }
                    break;
            }
        }

        if (testFile == null || className == null || methodName == null) {
            System.err.println("Usage: <testFile> <className> <methodName> [--outputDir <dir>] -- <maven command...>");
            return null;
        }

        return new Arguments(projectRoot, testFile, className, methodName, outputDir, new ArrayList<>(commandArgs));
    }

    private record Arguments(Path projectRoot,
                              Path testFile,
                              String className,
                              String methodName,
                              Path outputDirectory,
                              List<String> command) {
    }
}
