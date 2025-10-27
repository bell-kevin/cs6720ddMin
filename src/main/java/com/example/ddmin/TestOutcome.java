package com.example.ddmin;

/**
 * Represents the outcome of executing a single test method through Maven.
 */
public final class TestOutcome {
    private final int exitCode;
    private final String output;

    public TestOutcome(int exitCode, String output) {
        this.exitCode = exitCode;
        this.output = output;
    }

    public int getExitCode() {
        return exitCode;
    }

    public String getOutput() {
        return output;
    }

    public boolean failedWithAssertion() {
        if (exitCode == 0) {
            return false;
        }
        String normalized = output == null ? "" : output;
        return normalized.contains("Failures:") && !normalized.contains("Failures: 0");
    }
}
