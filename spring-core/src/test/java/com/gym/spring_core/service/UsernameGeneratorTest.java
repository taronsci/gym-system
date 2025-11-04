package com.gym.spring_core.service;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UsernameGeneratorTest {

    @Test
    void testGivesCorrectFormatUsername() {
        Map<Long, Trainer> existing = new HashMap<>();
        Trainer t = new Trainer();
        t.setUsername("John.Doe");
        t.setUserId(1L);
        existing.put(1L, t);

        UsernameGenerator generator = new UsernameGenerator();
        String username = generator.calculateUsername(2L, "John", "Doe", existing::values,
                Trainer::getUserId, Trainer::getUsername);

        assertEquals("John.Doe1", username);
    }
}
