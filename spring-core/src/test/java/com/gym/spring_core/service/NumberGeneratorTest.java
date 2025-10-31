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
    void generateId_ShouldIncrementSequentially() {
        long firstId = numberGenerator.generateId();
        long secondId = numberGenerator.generateId();

        assertEquals(firstId + 1, secondId);
    }

    @Test
    void generatePassword_ShouldReturnRandomStringOfValidCharacters() {
        String password = numberGenerator.generatePassword();

        assertNotNull(password);
        assertEquals(10, password.length());

        String allowed = numberGenerator.getCharacters();
        for (char c : password.toCharArray()) {
            assertTrue(allowed.indexOf(c) >= 0, "Invalid character in password: " + c);
        }
    }

    @Test
    void generatePassword_ShouldUsuallyProduceDifferentValues() {
        String pass1 = numberGenerator.generatePassword();
        String pass2 = numberGenerator.generatePassword();

        assertNotEquals(pass1, pass2, "Passwords should not be identical (most of the time :)");
    }
}
