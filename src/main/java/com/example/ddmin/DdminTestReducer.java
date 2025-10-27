package com.example.ddmin;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.NodeList;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of the ddmin algorithm specialised for JUnit tests that consist of a flat
 * sequence of statements. The reducer rewrites the test method while repeatedly executing
 * the target test through Maven until a minimal failing variant is produced.
 */
public class DdminTestReducer {
    private final Path projectRoot;
    private final Path testFile;
    private final String targetClassName;
    private final String targetMethodName;
    private final TestRunner testRunner;

    private CompilationUnit compilationUnit;
    private MethodDeclaration methodDeclaration;
    private List<Statement> originalStatements;

    public DdminTestReducer(Path projectRoot,
                             Path testFile,
                             String targetClassName,
                             String targetMethodName,
                             TestRunner testRunner) {
        this.projectRoot = projectRoot;
        this.testFile = testFile;
        this.targetClassName = targetClassName;
        this.targetMethodName = targetMethodName;
        this.testRunner = testRunner;
    }

    public void reduce(Path outputDirectory) throws IOException, InterruptedException {
        parseTestFile();
        List<Statement> minimalStatements = runDdmin();
        applyStatements(minimalStatements);
        persistChanges();
        if (outputDirectory != null) {
            Files.createDirectories(outputDirectory);
            Path outputFile = outputDirectory.resolve(targetClassName + "_" + targetMethodName + "_reduced.java");
            Files.writeString(outputFile, compilationUnit.toString(), StandardCharsets.UTF_8);
        }
    }

    private void parseTestFile() throws IOException {
        compilationUnit = StaticJavaParser.parse(testFile);
        String simpleClassName = targetClassName.contains(".")
                ? targetClassName.substring(targetClassName.lastIndexOf('.') + 1)
                : targetClassName;
        Optional<ClassOrInterfaceDeclaration> classDecl = compilationUnit.findFirst(ClassOrInterfaceDeclaration.class,
                declaration -> declaration.getNameAsString().equals(simpleClassName));
        if (classDecl.isEmpty()) {
            throw new IllegalStateException("Unable to locate class " + targetClassName + " in " + testFile);
        }
        methodDeclaration = classDecl.get().getMethodsByName(targetMethodName).stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Unable to locate method " + targetMethodName));
        BlockStmt body = methodDeclaration.getBody()
                .orElseThrow(() -> new IllegalStateException("Test method must have a body"));
        originalStatements = new ArrayList<>();
        for (Statement statement : body.getStatements()) {
            originalStatements.add(statement.clone());
        }
    }

    private List<Statement> runDdmin() throws IOException, InterruptedException {
        List<Statement> current = cloneStatements(originalStatements);
        int n = 2;
        while (current.size() >= 1) {
            boolean reductionFound = false;
            int subsetSize = Math.max(1, (int) Math.ceil((double) current.size() / n));
            for (int start = 0; start < current.size(); start += subsetSize) {
                List<Statement> candidate = cloneStatements(current);
                int end = Math.min(start + subsetSize, candidate.size());
                candidate.subList(start, end).clear();
                if (candidate.isEmpty()) {
                    continue;
                }
                if (keepsFailure(candidate, current)) {
                    current = cloneStatements(candidate);
                    System.out.println("Reduction successful, statements left: " + current.size());
                    n = Math.max(n - 1, 2);
                    reductionFound = true;
                    break;
                }
            }
            if (!reductionFound) {
                if (n >= current.size()) {
                    break;
                }
                n = Math.min(current.size(), n * 2);
            }
        }
        return current;
    }

    private boolean keepsFailure(List<Statement> candidate, List<Statement> baseline) throws IOException, InterruptedException {
        applyStatements(candidate);
        persistChanges();
        TestOutcome outcome = testRunner.run();
        boolean interesting = outcome.failedWithAssertion();
        System.out.println("Candidate size " + candidate.size() + " keeps failure: " + interesting);
        if (!interesting) {
            System.out.println("Test output was:\n" + outcome.getOutput());
        }
        applyStatements(baseline);
        persistChanges();
        return interesting;
    }

    private void applyStatements(List<Statement> statements) {
        BlockStmt body = methodDeclaration.getBody().orElseThrow();
        NodeList<Statement> nodeList = new NodeList<>();
        for (Statement statement : statements) {
            nodeList.add(statement.clone());
        }
        body.setStatements(nodeList);
    }

    private void persistChanges() throws IOException {
        Files.writeString(testFile, compilationUnit.toString(), StandardCharsets.UTF_8);
    }

    private static List<Statement> cloneStatements(List<Statement> source) {
        List<Statement> clones = new ArrayList<>(source.size());
        for (Statement statement : source) {
            clones.add(statement.clone());
        }
        return clones;
    }
}
