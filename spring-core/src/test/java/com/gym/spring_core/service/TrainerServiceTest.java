package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dto.TrainerDTO;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Specialization;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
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

    @Mock
    private UsernameGenerator usernameGenerator;

    @InjectMocks
    private TrainerService trainerService;

    @BeforeEach
    void setUp() {
        trainerDAO = mock(TrainerDAO.class);
        numberGenerator = mock(NumberGenerator.class);
        usernameGenerator = mock(UsernameGenerator.class);

        trainerService = new TrainerService(trainerDAO);
        trainerService.setNumberGenerator(numberGenerator);
        trainerService.setUsernameGenerator(usernameGenerator);

        when(numberGenerator.generateId()).thenReturn(1L, 2L);
        when(numberGenerator.generatePassword()).thenReturn("pass123");

        when(usernameGenerator.calculateUsername(
                any(),
                eq("Dave"),
                eq("Miller"),
                any(),
                any(),
                any()
        )).thenReturn("Dave.Miller");
        when(usernameGenerator.calculateUsername(
                any(),
                eq("Johnny"),
                eq("Doe"),
                any(),
                any(),
                any()
        )).thenReturn("Johnny.Doe");
    }

    @Test
    void testCreateTrainer() {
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

    @Test
    void testUsernameGenerator_uniqueUsername() {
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
