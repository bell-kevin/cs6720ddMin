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
    }
}
