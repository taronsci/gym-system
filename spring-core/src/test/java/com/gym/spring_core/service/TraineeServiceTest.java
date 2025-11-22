package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.AuthValidator;
import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.data.UserData;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private NumberGenerator numberGenerator;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private AuthValidator authValidator;

    @InjectMocks
    private TraineeService traineeService;

    @BeforeEach
    void setUp() {
        traineeService.setNumberGenerator(numberGenerator);
        traineeService.setUsernameGenerator(usernameGenerator);
        authValidator = new AuthValidator(traineeRepository, trainerRepository);
    }

    @Test
    void testCreateTrainee() {
        when(numberGenerator.generatePassword()).thenReturn("pass123");
        when(usernameGenerator.calculateUsername(
                any(),
                eq("John"),
                eq("Doe")
        )).thenReturn("John.Doe");

        TraineeData dto = new TraineeData(
                new UserData(
                        null,
                        "John",
                        "Doe",
                        true
                ),
                LocalDate.of(1990, 1, 1),
                "123 Street"
        );

        Trainee savedTrainee = new Trainee();
        savedTrainee.setUserId(1L);
        savedTrainee.setFirstName("John");
        savedTrainee.setLastName("Doe");
        when(traineeRepository.save(any(Trainee.class))).thenReturn(savedTrainee);

        Long id = traineeService.createTrainee(dto);

        assertEquals(1L, id);

        ArgumentCaptor<Trainee> captor = ArgumentCaptor.forClass(Trainee.class);
        verify(traineeRepository).save(captor.capture());

        Trainee saved = captor.getValue();
        assertEquals("John.Doe", saved.getUsername());
        assertEquals("pass123", saved.getPassword());
        assertEquals("123 Street", saved.getAddress());

        assertTrue(saved.getIsActive());
    }

    @Test
    void testUpdateTrainee() {
        when(usernameGenerator.calculateUsername(
                anyLong(),
                eq("Johnny"),
                eq("Doe")
        )).thenReturn("Johnny.Doe");

        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setFirstName("John");
        existing.setLastName("Doe");
        existing.setUsername("John.Doe");
        existing.setPassword("abc");
        existing.setIsActive(true);

        when(traineeRepository.findById(id)).thenReturn(Optional.of(existing));

        TraineeData dto = new TraineeData(
                new UserData(
                        null,
                        "Johnny",
                        null,
                        false
                ),
                LocalDate.of(1990, 1, 1),
                "456 Ave"
        );

        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        AuthContext authContext = new AuthContext("John.Doe", "abc");
        authValidator.validate(authContext);

        existing = traineeService.updateTrainee(id, dto, authContext);

        assertEquals(1L, existing.getUserId());
        assertEquals("Johnny", existing.getFirstName());
        assertEquals("Doe", existing.getLastName());
        assertEquals("Johnny.Doe", existing.getUsername());
        assertEquals(LocalDate.of(1990, 1, 1), existing.getDayOfBirth());
        assertEquals("456 Ave", existing.getAddress());

        verify(traineeRepository).save(existing);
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

        assertThrows(EntityNotFoundException.class, () ->
                authValidator.validate(authContext));
    }

    @Test
    void testUpdateTraineeLastNameNull() {
        String username = "John.Doe";

        Trainee existingTrainee = new Trainee();
        existingTrainee.setUserId(1L);
        existingTrainee.setFirstName("John");
        existingTrainee.setLastName("Doe");
        existingTrainee.setUsername(username);
        existingTrainee.setPassword("password123");
        existingTrainee.setIsActive(true);

        TraineeData traineeData = new TraineeData(
                new UserData(1L,
                        "Johnny",
                        null,
                        true),
                LocalDate.of(1990, 1, 1),
                "456 Ave"
        );

        Validator validator;
        try (ValidatorFactory factory = Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()) {
            validator = factory.getValidator();
        }
        Set<ConstraintViolation<TraineeData>> violations = validator.validate(traineeData);

        boolean lastNameInvalid = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("userData.lastName"));

        assertTrue(lastNameInvalid, "Validation should fail because lastName is null");
    }

    @Test
    void testDeleteTraineeByIdSuccess() {
        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setUsername("John.Doe");
        existing.setPassword("abc");

        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(existing));
        AuthContext authContext = new AuthContext("John.Doe", "abc");
        authValidator.validate(authContext);

        when(traineeRepository.findById(id)).thenReturn(Optional.of(existing));

        String username = traineeService.deleteTraineeById(id, authContext);

        assertEquals("John.Doe", username);
        verify(traineeRepository).deleteById(id);
        verify(traineeRepository, times(1)).deleteById(id);
    }

    @Test
    void testDeleteTraineeByIdNotFound() {
        Long userId = 1L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        when(traineeRepository.findById(userId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                traineeService.deleteTraineeById(userId, authContext));

        assertTrue(ex.getMessage().contains("Trainee"));
        verify(traineeRepository, never()).deleteById(any());
    }

    @Test
    void testDeleteTraineeByUsernameSuccess() {
        String username = "John.Doe";
        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setUsername(username);
        existing.setPassword("abc");

        when(traineeRepository.findByUsername(username)).thenReturn(Optional.of(existing));
        AuthContext authContext = new AuthContext(username, "abc");
        authValidator.validate(authContext);

        when(traineeRepository.deleteByUsername(username)).thenReturn(1);

        assertDoesNotThrow(() -> traineeService.deleteTraineeByUsername(username, authContext));

        verify(traineeRepository).deleteByUsername(username);
        verify(traineeRepository, times(1)).deleteByUsername(username);
    }

    @Test
    void testDeleteTraineeByUsernameNotFound() {
        String username = "John.Doe";
        AuthContext authContext = new AuthContext(username, "abc");

        when(traineeRepository.deleteByUsername(username)).thenReturn(0);

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                traineeService.deleteTraineeByUsername(username, authContext));

        assertTrue(ex.getMessage().contains(username));
        verify(traineeRepository, times(1)).deleteByUsername(username);
    }

    @Test
    void testGetUsername() {
        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setUsername("John.Doe");
        existing.setPassword("abc");

        AuthContext authContext = new AuthContext("John.Doe", "abc");
        when(traineeRepository.findById(id)).thenReturn(Optional.of(existing));

        String username = traineeService.getUsername(id, authContext);

        assertEquals("John.Doe", username);
    }

    @Test
    void testGetByUsernameSuccess() {
        String username = "John.Doe";
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        trainee.setUserId(1L);
        trainee.setPassword("abc");

        AuthContext authContext = new AuthContext(username, "abc");
        when(traineeRepository.findByUsername(username)).thenReturn(Optional.of(trainee));
        authValidator.validate(authContext);

        Trainee result = traineeService.getByUsername(username, authContext);

        assertNotNull(result);
        assertEquals(username, result.getUsername());
        verify(traineeRepository, times(2)).findByUsername(username);
    }

    @Test
    void testGetByUsernameNotFound() {
        String username = "John.Doe";
        AuthContext authContext = new AuthContext(username, "abc");

        when(traineeRepository.findByUsername(username)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                traineeService.getByUsername(username, authContext));

        assertTrue(ex.getMessage().contains(username));
        verify(traineeRepository, times(1)).findByUsername(username);
    }

    @Test
    void testChangeActiveSuccess() {
        Long userId = 1L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainee trainee = new Trainee();
        trainee.setUserId(userId);
        trainee.setUsername("John.Doe");
        trainee.setIsActive(true);

        when(traineeRepository.findById(userId)).thenReturn(Optional.of(trainee));

        when(traineeRepository.save(any(Trainee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Trainee updated = traineeService.changeActive(userId, authContext);

        assertNotNull(updated);
        assertFalse(updated.getIsActive());
        verify(traineeRepository, times(1)).save(trainee);
    }

    @Test
    void testChangeActiveNonIdempotent() {
        Long userId = 1L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainee trainee = new Trainee();
        trainee.setUserId(userId);
        trainee.setUsername("John.Doe");
        trainee.setIsActive(true);

        when(traineeRepository.findById(userId)).thenReturn(Optional.of(trainee));
        when(traineeRepository.save(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Trainee first = traineeService.changeActive(userId, authContext);
        assertFalse(first.getIsActive());

        Trainee second = traineeService.changeActive(userId, authContext);
        assertTrue(second.getIsActive());

        Trainee third = traineeService.changeActive(userId, authContext);
        assertFalse(third.getIsActive());

        verify(traineeRepository, times(3)).save(trainee);
    }

    @Test
    void testSetPasswordSuccess() {
        Long userId = 1L;
        String newPassword = "newSecret123";
        AuthContext authContext = new AuthContext("John.Doe", "oldPassword");

        Trainee trainee = new Trainee();
        trainee.setUserId(userId);
        trainee.setUsername("John.Doe");
        trainee.setPassword("oldPassword");

        when(traineeRepository.findById(userId)).thenReturn(Optional.of(trainee));
        when(traineeRepository.save(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Trainee updated = traineeService.setPassword(userId, newPassword, authContext);

        assertNotNull(updated);
        assertEquals(newPassword, updated.getPassword());
        verify(traineeRepository, times(1)).findById(userId);
        verify(traineeRepository, times(1)).save(trainee);
    }

    @Test
    void testSetPasswordNotFound() {
        Long userId = 1L;
        String newPassword = "newSecret123";
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        when(traineeRepository.findById(userId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                traineeService.setPassword(userId, newPassword, authContext));

        assertTrue(ex.getMessage().contains(userId.toString()));
        verify(traineeRepository, times(1)).findById(userId);
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void testAddTrainerSuccess() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainee trainee = new Trainee();
        trainee.setUserId(traineeId);

        Trainer trainer = new Trainer();
        trainer.setUserId(trainerId);

        when(traineeRepository.findById(traineeId)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findById(trainerId)).thenReturn(Optional.of(trainer));
        when(traineeRepository.save(trainee)).thenReturn(trainee);

        Trainee result = traineeService.addTrainer(traineeId, trainerId, authContext);

        assertTrue(result.getTrainers().contains(trainer));
        assertTrue(trainer.getTrainees().contains(trainee));
        verify(traineeRepository, times(1)).save(trainee);
    }

    @Test
    void testAddTrainerAlreadyPresent() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainee trainee = new Trainee();
        trainee.setUserId(traineeId);

        Trainer trainer = new Trainer();
        trainer.setUserId(trainerId);

        trainee.getTrainers().add(trainer);
        trainer.getTrainees().add(trainee);

        when(traineeRepository.findById(traineeId)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findById(trainerId)).thenReturn(Optional.of(trainer));
        when(traineeRepository.save(trainee)).thenReturn(trainee);

        Trainee result = traineeService.addTrainer(traineeId, trainerId, authContext);

        assertEquals(1, result.getTrainers().size());
        assertEquals(1, trainer.getTrainees().size());
        verify(traineeRepository, times(1)).save(trainee);
    }

    @Test
    void testAddTrainerNotFound() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainee trainee = new Trainee();
        trainee.setUserId(traineeId);

        when(traineeRepository.findById(traineeId)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findById(trainerId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                traineeService.addTrainer(traineeId, trainerId, authContext));

        assertTrue(ex.getMessage().contains(trainerId.toString()));
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void testRemoveTrainerSuccess() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainee trainee = new Trainee();
        trainee.setUserId(traineeId);

        Trainer trainer = new Trainer();
        trainer.setUserId(trainerId);

        trainee.getTrainers().add(trainer);
        trainer.getTrainees().add(trainee);

        when(traineeRepository.findById(traineeId)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findById(trainerId)).thenReturn(Optional.of(trainer));
        when(traineeRepository.save(trainee)).thenReturn(trainee);

        Trainee result = traineeService.removeTrainer(traineeId, trainerId, authContext);

        assertFalse(result.getTrainers().contains(trainer));
        assertFalse(trainer.getTrainees().contains(trainee));
        verify(traineeRepository, times(1)).save(trainee);
    }

    @Test
    void testRemoveTrainer_trainerNotFound() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainee trainee = new Trainee();
        trainee.setUserId(traineeId);

        when(traineeRepository.findById(traineeId)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findById(trainerId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                traineeService.removeTrainer(traineeId, trainerId, authContext));

        assertTrue(ex.getMessage().contains(trainerId.toString()));
        verify(traineeRepository, never()).save(any());
    }
}

