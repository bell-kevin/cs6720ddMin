package com.example.calculator;

/**
 * Simple calculator with an intentional defect that increments the subtraction result.
 */
public class Calculator {

    public int subtract(int left, int right) {
        // Intentional bug: returning the correct subtraction result plus one.
        return left - right + 1;
    }
}
