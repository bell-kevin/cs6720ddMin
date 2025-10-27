package com.example.tests;

import com.example.calculator.Calculator;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CalculatorTest {

    @Test
    public void testSubtractionMaintainsIdentity() {
        Calculator calculator = new Calculator();
        int difference = calculator.subtract(20, 10);
        assertEquals("Expected 10 after subtracting", 10, difference);

        int negativeNumbers = calculator.subtract(-4, -9);
        assertEquals("Difference of negative numbers should be five", 5, negativeNumbers);

        int zeroBaseline = calculator.subtract(0, 0);
        assertEquals("Zero minus zero should remain zero", 0, zeroBaseline);

        int aroundZero = calculator.subtract(5, 5);
        assertEquals("Subtracting identical numbers should return zero", 0, aroundZero);

        int chainedComputation = calculator.subtract(calculator.subtract(3, 1), 1);
        assertEquals("Chained subtraction should still be one", 1, chainedComputation);
    }
}
