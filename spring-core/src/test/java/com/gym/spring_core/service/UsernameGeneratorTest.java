package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UsernameGeneratorTest {

    @InjectMocks
    private UsernameGenerator generator;

    @Mock
    private TraineeDAO traineeDAO;

    @Mock
    private TrainerDAO trainerDAO;

    @Test
    void testGivesCorrectFormatUsername() {
        Map<Long, Trainer> existing = new HashMap<>();
        Trainer t = new Trainer();
        t.setUsername("John.Doe");
        t.setUserId(1L);
        existing.put(1L, t);

        when(trainerDAO.getAllTrainers()).thenReturn(existing);

        String username = generator.calculateUsername(2L, "John", "Doe");

        assertEquals("John.Doe1", username);
    }
}
