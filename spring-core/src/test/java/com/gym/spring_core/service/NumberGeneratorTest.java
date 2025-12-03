package com.gym.spring_core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NumberGeneratorTest {

    private NumberGenerator numberGenerator;

    @BeforeEach
    void setUp() {
        numberGenerator = new NumberGenerator();
    }

    @Test
    void testIdIncrementsSequentially() {
        long firstId = numberGenerator.generateId();
        long secondId = numberGenerator.generateId();

        assertEquals(firstId + 1, secondId);
    }

    @Test
    void testGeneratePasswordReturnsStringOfValidCharacters() {
        String password = numberGenerator.generatePassword();

        assertNotNull(password);
        assertEquals(10, password.length());

        String allowed = numberGenerator.getCharacters();

        assertTrue(password.chars().allMatch(c -> allowed.indexOf(c) >= 0), "Invalid character in password");
    }

    @Test
    void testGeneratePasswordRandomness() {
        String pass1 = numberGenerator.generatePassword();
        String pass2 = numberGenerator.generatePassword();

        assertNotEquals(pass1, pass2, "Passwords should not be identical (most of the time :)");
    }
}
