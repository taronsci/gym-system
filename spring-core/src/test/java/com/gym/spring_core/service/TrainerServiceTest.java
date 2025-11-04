package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dto.TrainerDTO;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Specialization;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TrainerServiceTest {

    @Mock
    private TrainerDAO trainerDAO;

    @Mock
    private NumberGenerator numberGenerator;

    @Mock
    private UsernameGenerator usernameGenerator;

    @InjectMocks
    private TrainerService trainerService;

    @BeforeEach
    void setUp() {
        trainerService.setNumberGenerator(numberGenerator);
        trainerService.setUsernameGenerator(usernameGenerator);
    }

    @Test
    void testCreateTrainer() {
        when(numberGenerator.generateId()).thenReturn(1L);
        when(numberGenerator.generatePassword()).thenReturn("pass123");
        when(usernameGenerator.calculateUsername(
                any(),
                eq("David"),
                eq("Miller"),
                any(),
                any(),
                any()
        )).thenReturn("David.Miller");

        TrainerDTO dto = new TrainerDTO(
            new UserDTO(
                null,
                "David",
                "Miller",
                true
            ),
            Specialization.NUTRITION,
            TrainingType.CARDIO
        );

        Long id = trainerService.createTrainer(dto);

        assertEquals(1L, id);

        verify(trainerDAO).addTrainer(any(Trainer.class));
    }

    @Test
    void testUpdateTrainer() {
        when(usernameGenerator.calculateUsername(
                eq(1L),
                eq("Dave"),
                eq("Miller"),
                any(),
                any(),
                any()
        )).thenReturn("Dave.Miller");

        Trainer existing = new Trainer();
        existing.setUserId(1L);
        existing.setFirstName("David");
        existing.setLastName("Miller");
        existing.setUsername("David.Miller");
        existing.setActive(true);

        when(trainerDAO.getTrainer(1L)).thenReturn(Optional.of(existing));

        TrainerDTO dto = new TrainerDTO(
            new UserDTO(
                null,
                "Dave",
                "Miller",
                false
            ),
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
