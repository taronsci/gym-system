package com.gym.spring_core.auth;

import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.data.TrainerProfileResponse;
import com.gym.spring_core.data.UserData;
import com.gym.spring_core.exception.InvalidCredentialsException;
import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.TrainingType;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthValidatorTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private Counter failedValidationCounter;

    @Mock
    private MeterRegistry meterRegistry;

    private AuthValidator authValidator;

    @BeforeEach
    void setUp() throws IllegalAccessException, NoSuchFieldException {
        authValidator = Mockito.spy(
                new AuthValidator(traineeRepository, trainerRepository, meterRegistry)
        );
        Field counterField = AuthValidator.class.getDeclaredField("failedValidationCounter");
        counterField.setAccessible(true);
        counterField.set(authValidator, failedValidationCounter);
    }

    @Test
    void testUpdateTraineeValidationFail() {
        String username = "John.Doe";

        Trainee existingTrainee = new Trainee();
        existingTrainee.setUserId(1L);
        existingTrainee.setFirstName("John");
        existingTrainee.setLastName("Doe");
        existingTrainee.setUsername(username);
        existingTrainee.setPassword("password123");
        existingTrainee.setIsActive(true);

        AuthContext authContext = new AuthContext("John", "password123");

        when(traineeRepository.findByUsername("John")).thenReturn(Optional.empty());
        doNothing().when(failedValidationCounter).increment();

        assertThrows(InvalidCredentialsException.class, () ->
                authValidator.validate(authContext));
    }

    @Test
    void testUpdateTraineeValidationSuccess() {
        String username = "John.Doe";

        Trainee existingTrainee = new Trainee();
        existingTrainee.setUserId(1L);
        existingTrainee.setFirstName("John");
        existingTrainee.setLastName("Doe");
        existingTrainee.setUsername(username);
        existingTrainee.setPassword("password123");
        existingTrainee.setIsActive(true);

        AuthContext authContext = new AuthContext(username, "password123");

        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(existingTrainee));

        assertDoesNotThrow(() -> authValidator.validate(authContext));
    }

    @Test
    void testUpdateTrainerValidationFail() {
        String username = "John.Doe";

        Trainer existingTrainer = new Trainer();
        existingTrainer.setUserId(1L);
        existingTrainer.setFirstName("John");
        existingTrainer.setLastName("Doe");
        existingTrainer.setUsername(username);
        existingTrainer.setPassword("password123");
        existingTrainer.setIsActive(true);

        AuthContext authContext = new AuthContext("John", "password");

        when(trainerRepository.findByUsername("John")).thenReturn(Optional.of(existingTrainer));

        assertThrows(InvalidCredentialsException.class, () ->
                authValidator.validate(authContext));
    }

}
