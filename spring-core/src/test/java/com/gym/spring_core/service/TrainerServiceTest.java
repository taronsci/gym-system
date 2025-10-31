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

    @InjectMocks
    private TrainerService trainerService;

    @BeforeEach
    void setUp() {
        trainerDAO = mock(TrainerDAO.class);
        numberGenerator = mock(NumberGenerator.class);

        trainerService = new TrainerService(trainerDAO);
        trainerService.setGenerator(numberGenerator);

        when(numberGenerator.generateId()).thenReturn(1L, 2L);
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
    @Test
    void createTrainee_ShouldGenerateUniqueUsernames() {
        Map<Long, Trainer> testStorage = new HashMap<>();

        when(trainerDAO.getAllTrainers()).thenAnswer(invocation -> new HashMap<>(testStorage));

        doAnswer(invocation -> {
            Trainer t = invocation.getArgument(0);
            testStorage.put(t.getUserId(), t);
            return null;
        }).when(trainerDAO).addTrainer(any(Trainer.class));

        UserDTO dto1 = new UserDTO(
                null,
                "John",
                "Doe",
                true,
                null,
                null,
                Specialization.PHYSICAL_THERAPY,
                null);
        Long id1 = trainerService.createTrainer(dto1);
        assertEquals(1L, id1);

        UserDTO dto2 = new UserDTO(
                null,
                "John",
                "Doe",
                true,
                null,
                null,
                Specialization.GENERAL,
                null);
        Long id2 = trainerService.createTrainer(dto2);
        assertEquals(2L, id2);

        Trainer first = testStorage.get(1L);
        Trainer second = testStorage.get(2L);

        assertEquals("John.Doe", first.getUsername());
        assertEquals("John.Doe1", second.getUsername());
    }
}
