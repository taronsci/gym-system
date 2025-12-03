package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.TrainingType;
import jakarta.validation.*;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.gym.spring_core.data.UserData;
import com.gym.spring_core.model.Specialization;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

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
                eq("Miller")
        )).thenReturn("David.Miller");

        TrainerData dto = new TrainerData(
                new UserData(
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
                eq("Miller")
        )).thenReturn("Dave.Miller");

        Trainer existing = new Trainer();
        existing.setUserId(1L);
        existing.setFirstName("David");
        existing.setLastName("Miller");
        existing.setUsername("David.Miller");
        existing.setActive(true);

        when(trainerDAO.getTrainer(1L)).thenReturn(Optional.of(existing));

        TrainerData dto = new TrainerData(
                new UserData(
                        null,
                        "Dave",
                        "Miller",
                        false
                ),
                Specialization.STRENGTH_AND_CONDITIONING,
                TrainingType.STRENGTH
        );

        doAnswer(invocation -> {
            String username = invocation.getArgument(1);
            TrainerData data = invocation.getArgument(2);

            existing.setFirstName(data.userData().firstName());
            existing.setLastName(data.userData().lastName());
            existing.setActive(data.userData().isActive());
            existing.setUsername(username);

            return null;
        }).when(trainerDAO).updateTrainer(1L, "Dave.Miller", dto);

        trainerService.updateTrainer(1L, dto);

        assertEquals("Dave", existing.getFirstName());
        assertEquals("Dave", existing.getFirstName());
        assertEquals("Miller", existing.getLastName());
        assertEquals("Dave.Miller", existing.getUsername());
        assertFalse(existing.isActive());

        verify(trainerDAO).updateTrainer(1L, "Dave.Miller", dto);
    }

    @Test
    void testCreateTraineeLastNameNull() {
        TrainerData trainerData = new TrainerData(
                new UserData(null,
                        "Johnny",
                        null,
                        true),
                Specialization.PHYSICAL_THERAPY,
                TrainingType.STRENGTH
        );

        Validator validator;
        try (ValidatorFactory factory = Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()) {
            validator = factory.getValidator();
        }
        Set<ConstraintViolation<TrainerData>> violations = validator.validate(trainerData);

        boolean lastNameInvalid = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("userData.lastName"));

        assertTrue(lastNameInvalid, "Validation should fail because lastName is null");
    }

}
