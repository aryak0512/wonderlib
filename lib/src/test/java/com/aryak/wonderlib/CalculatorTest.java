package com.aryak.wonderlib;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculatorTest {

    Calculator calculator = new Calculator();

    @Test
    void add() {
        int ans = calculator.add(2, 3);
        assertEquals(5, ans);
    }

    @Test
    void subtract() {
        int ans = calculator.subtract(2, 3);
        assertEquals(-1, ans);
    }

    @Test
    void multiply() {
        int ans = calculator.multiply(2, 3);
        assertEquals(16, ans);
    }
}