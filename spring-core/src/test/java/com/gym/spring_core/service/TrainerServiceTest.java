package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.AuthValidator;
import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.TrainingType;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.gym.spring_core.data.UserData;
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
    private TrainerRepository trainerRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private NumberGenerator numberGenerator;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private AuthValidator authValidator;

    @InjectMocks
    private TrainerService trainerService;

    @BeforeEach
    void setUp() {
        trainerService.setNumberGenerator(numberGenerator);
        trainerService.setUsernameGenerator(usernameGenerator);
        authValidator = new AuthValidator(traineeRepository, trainerRepository);
    }

    @Test
    void testCreateTrainer() {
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
                Specialization.GENERAL
        );

        TrainingType tt = new TrainingType();
        tt.setTrainingName(Specialization.GENERAL);

        when(trainingTypeRepository.findByTrainingName(Specialization.GENERAL)).thenReturn(Optional.of(tt));

        Trainer savedTrainer = new Trainer();
        savedTrainer.setUserId(1L);
        savedTrainer.setFirstName("David");
        savedTrainer.setLastName("Miller");
        when(trainerRepository.save(any(Trainer.class))).thenReturn(savedTrainer);

        Long id = trainerService.createTrainer(dto);

        assertEquals(1L, id);

        verify(trainerRepository).save(any(Trainer.class));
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
        existing.setPassword("abc");
        existing.setIsActive(true);

        when(trainerRepository.findById(1L)).thenReturn(Optional.of(existing));

        TrainerData dto = new TrainerData(
                new UserData(
                        null,
                        "Dave",
                        "Miller",
                        false
                ),
                Specialization.STRENGTH_AND_CONDITIONING
        );

        TrainingType tt = new TrainingType();
        tt.setTrainingName(Specialization.STRENGTH_AND_CONDITIONING);

        when(trainingTypeRepository.findByTrainingName(Specialization.STRENGTH_AND_CONDITIONING)).thenReturn(Optional.of(tt));
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        AuthContext authContext = new AuthContext("John.Doe", "abc");
        authValidator.validate(authContext);
        Trainer updated = trainerService.updateTrainer(1L, dto,authContext);

        assertEquals("Dave", updated.getFirstName());
        assertEquals("Dave", existing.getFirstName());
        assertEquals("Miller", existing.getLastName());
        assertEquals("Dave.Miller", existing.getUsername());
        assertTrue(existing.getIsActive());

        verify(trainerRepository).save(existing);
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

        TrainerData trainerData = new TrainerData(
                new UserData(1L,
                        "Johnny",
                        "Smith",
                        true),
                Specialization.PHYSICAL_THERAPY
        );

        AuthContext authContext = new AuthContext("John", "password123");

        when(trainerRepository.findById(1L)).thenReturn(Optional.of(existingTrainer));
        when(trainerRepository.findByUsername("John")).thenReturn(Optional.of(existingTrainer));
        when(usernameGenerator.calculateUsername(eq(1L), anyString(), anyString()))
                .thenReturn("Johnny.Smith");

        authValidator.validate(authContext);

        TrainingType tt = new TrainingType();
        tt.setTrainingName(Specialization.PHYSICAL_THERAPY);

        when(trainingTypeRepository.findByTrainingName(Specialization.PHYSICAL_THERAPY)).thenReturn(Optional.of(tt));

        Trainer updated = trainerService.updateTrainer(1L, trainerData, authContext);

        verify(trainerRepository).save(updated);
        assertEquals("Johnny.Smith", updated.getUsername());
    }

    //from here
    @Test
    void testGetByUsernameSuccess() {
        String username = "John.Doe";
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setUserId(1L);
        trainer.setPassword("abc");

        AuthContext authContext = new AuthContext(username, "abc");
        when(trainerRepository.findByUsername(username)).thenReturn(Optional.of(trainer));
        authValidator.validate(authContext);

        Trainer result = trainerService.getByUsername(username, authContext);

        assertNotNull(result);
        assertEquals(username, result.getUsername());
        verify(trainerRepository, times(2)).findByUsername(username);
    }

    @Test
    void testGetByUsernameNotFound() {
        String username = "John.Doe";
        AuthContext authContext = new AuthContext(username, "abc");

        when(trainerRepository.findByUsername(username)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                trainerService.getByUsername(username, authContext));

        assertTrue(ex.getMessage().contains(username));
        verify(trainerRepository, times(1)).findByUsername(username);
    }

    @Test
    void testChangeActiveSuccess() {
        Long userId = 1L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainer trainer = new Trainer();
        trainer.setUserId(userId);
        trainer.setUsername("John.Doe");
        trainer.setIsActive(true);

        when(trainerRepository.findById(userId)).thenReturn(Optional.of(trainer));

        when(trainerRepository.save(any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Trainer updated = trainerService.changeActive(userId, authContext);

        assertNotNull(updated);
        assertFalse(updated.getIsActive());
        verify(trainerRepository, times(1)).save(trainer);
    }

    @Test
    void testChangeActiveNonIdempotent() {
        Long userId = 1L;
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        Trainer trainer = new Trainer();
        trainer.setUserId(userId);
        trainer.setUsername("John.Doe");
        trainer.setIsActive(true);

        when(trainerRepository.findById(userId)).thenReturn(Optional.of(trainer));
        when(trainerRepository.save(any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Trainer first = trainerService.changeActive(userId, authContext);
        assertFalse(first.getIsActive());

        Trainer second = trainerService.changeActive(userId, authContext);
        assertTrue(second.getIsActive());

        Trainer third = trainerService.changeActive(userId, authContext);
        assertFalse(third.getIsActive());

        verify(trainerRepository, times(3)).save(trainer);
    }

    @Test
    void testSetPasswordSuccess() {
        Long userId = 1L;
        String newPassword = "newSecret123";
        AuthContext authContext = new AuthContext("John.Doe", "oldPassword");

        Trainer trainer = new Trainer();
        trainer.setUserId(userId);
        trainer.setUsername("John.Doe");
        trainer.setPassword("oldPassword");

        when(trainerRepository.findById(userId)).thenReturn(Optional.of(trainer));
        when(trainerRepository.save(any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Trainer updated = trainerService.setPassword(userId, newPassword, authContext);

        assertNotNull(updated);
        assertEquals(newPassword, updated.getPassword());
        verify(trainerRepository, times(1)).findById(userId);
        verify(trainerRepository, times(1)).save(trainer);
    }

    @Test
    void testSetPasswordNotFound() {
        Long userId = 1L;
        String newPassword = "newSecret123";
        AuthContext authContext = new AuthContext("John.Doe", "abc");

        when(trainerRepository.findById(userId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () ->
                trainerService.setPassword(userId, newPassword, authContext));

        assertTrue(ex.getMessage().contains(userId.toString()));
        verify(trainerRepository, times(1)).findById(userId);
        verify(trainerRepository, never()).save(any());
    }

}
