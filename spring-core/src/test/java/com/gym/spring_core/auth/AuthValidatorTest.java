package com.gym.spring_core.auth;

import com.gym.spring_core.exception.InvalidCredentialsException;
import com.gym.spring_core.model.Trainee;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthValidatorTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private Counter adminValidationCounter;

    @Mock
    private MeterRegistry meterRegistry;

    private AuthValidator authValidator;

    @BeforeEach
    void setUp() throws IllegalAccessException, NoSuchFieldException {
        authValidator = Mockito.spy(
                new AuthValidator(traineeRepository, trainerRepository, meterRegistry)
        );
        Field counterField = AuthValidator.class.getDeclaredField("adminValidationCounter");
        counterField.setAccessible(true);
        counterField.set(authValidator, adminValidationCounter);
    }

    @Test
    void testTraineeValidationFail() {
        AuthContext authContext = new AuthContext("John.Doe", "pass123");

        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () ->
                authValidator.validate(authContext));
    }

    @Test
    void testTraineeValidationSuccess() {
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
    void testTrainerValidationFail() {
        AuthContext authContext = new AuthContext("John.Doe", "password");

        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () ->
                authValidator.validate(authContext));
    }

}
