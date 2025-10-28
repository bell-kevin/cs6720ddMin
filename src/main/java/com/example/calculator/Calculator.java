package com.example.calculator;

/**
 * Simple calculator used by the ddmin assignment. The subtraction method now
 * performs the correct arithmetic and acts as a regression guard for the bug
 * that previously added an extra one to the result.
 */
public class Calculator {

    public int subtract(int left, int right) {
        return left - right;
    }
}
