package com.gym.spring_core.service;


import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    void testCalculateUsernameWithNoConflicts() {
        when(traineeRepository.existsByUsername("John.Doe")).thenReturn(false);
        when(trainerRepository.existsByUsername("John.Doe")).thenReturn(false);

        String username = generator.calculateUsername(null, "John", "Doe");

        assertEquals("John.Doe", username);
    }

    @Test
    void testCalculateUsernameWithConflict() {
        when(traineeRepository.existsByUsername("John.Doe")).thenReturn(true);
        when(trainerRepository.existsByUsername("John.Doe")).thenReturn(false);

        when(traineeRepository.existsByUsername("John.Doe1")).thenReturn(false);
        when(trainerRepository.existsByUsername("John.Doe1")).thenReturn(false);

        String username = generator.calculateUsername(null, "John", "Doe");

        assertEquals("John.Doe1", username);
    }

    @Test
    void testCalculateUsernameWithUserIdProvided() {
        Long userId = 5L;

        when(traineeRepository.existsByUsernameAndUserIdNot("John.Doe", userId)).thenReturn(false);
        when(trainerRepository.existsByUsernameAndUserIdNot("John.Doe", userId)).thenReturn(false);

        String username = generator.calculateUsername(userId, "John", "Doe");

        assertEquals("John.Doe", username);
    }
}
