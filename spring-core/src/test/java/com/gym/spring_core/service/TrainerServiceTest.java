package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Specialization;

import org.junit.jupiter.api.Test;


import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TrainerServiceTest {

    @Mock
    private TrainerDAO trainerDAO;

    @Mock
    private NumberGenerator numberGenerator;

    @InjectMocks
    private TrainerService trainerService;

    @BeforeEach
    void setUp() {
        trainerDAO = mock(TrainerDAO.class);
        numberGenerator = mock(NumberGenerator.class);

        trainerService = new TrainerService(trainerDAO);
        trainerService.setGenerator(numberGenerator);

        // mock deterministic values
        when(numberGenerator.generateId()).thenReturn(1L);
        when(numberGenerator.generatePassword()).thenReturn("pass123");
    }

    @Test
    void testCreateTrainer() {
        UserDTO dto = new UserDTO(
                null,
                "David",
                "Miller",
                true,
                LocalDate.of(1985, 5, 5),
                "123 Street",
                Specialization.NUTRITION,
                TrainingType.CARDIO
        );

        Long id = trainerService.createTrainer(dto);

        assertEquals(1L, id);

        // verify that DAO was called
        verify(trainerDAO).addTrainer(any(Trainer.class));
    }

    @Test
    void testUpdateTrainer() {
        Trainer existing = new Trainer();
        existing.setUserId(1L);
        existing.setFirstName("David");
        existing.setLastName("Miller");
        existing.setUsername("David.Miller");
        existing.setActive(true);

        when(trainerDAO.getTrainer(1L)).thenReturn(Optional.of(existing));

        UserDTO dto = new UserDTO(
                null,
                "Dave",
                "Miller",
                false,
                null,
                null,
                Specialization.STRENGTH_AND_CONDITIONING,
                TrainingType.STRENGTH
        );

        boolean updated = trainerService.updateTrainer(1L, dto);

        assertTrue(updated);
        assertEquals("Dave", existing.getFirstName());
        assertEquals("Miller", existing.getLastName());
        assertEquals("Dave.Miller", existing.getUsername());
        assertFalse(existing.isActive());

        verify(trainerDAO).updateTrainer(1L, existing);
    }

}
