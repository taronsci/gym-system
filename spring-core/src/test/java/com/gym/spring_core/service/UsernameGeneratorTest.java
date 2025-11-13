package com.gym.spring_core.service;


import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UsernameGeneratorTest {

    @InjectMocks
    private UsernameGenerator generator;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Test
    void testGivesCorrectFormatUsername() {
        List<Trainer> existing = new ArrayList<>();

        Trainer t = new Trainer();
        t.setUsername("John.Doe");
        t.setUserId(1L);
        existing.add(t);

        when(trainerRepository.findAll()).thenReturn(existing);

        String username = generator.calculateUsername(2L, "John", "Doe");

        assertEquals("John.Doe1", username);
    }
}
