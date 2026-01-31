package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;

import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingServiceTest {

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private NumberGenerator numberGenerator;

    @Mock
    private TrainerMicroserviceClient trainerMicroserviceClient;

    @InjectMocks
    private TrainingService trainingService;

    private TrainingData trainingData;

    @BeforeEach
    void setUp() {
        trainingService.setNumberGenerator(numberGenerator);
    }

    @Test
    void testTrainingCreation() {
        trainingData = new TrainingData(
                "John.Doe",
                "John.Doe1",
                "Morning Session",
                1L,
                LocalDateTime.of(2025, 10, 31, 11,0),
                60
        );

        Trainer existingTrainer = new Trainer();
        existingTrainer.setUserId(101L);
        existingTrainer.setFirstName("John");
        existingTrainer.setLastName("Doe");
        existingTrainer.setUsername("John.Doe");
        existingTrainer.setIsActive(true);

        Trainee existingTrainee = new Trainee();
        existingTrainee.setUserId(202L);
        existingTrainee.setFirstName("John");
        existingTrainee.setLastName("Doe");
        existingTrainee.setUsername("John.Doe1");
        existingTrainee.setPassword("password123");
        existingTrainee.setIsActive(true);

        TrainingType tt = new TrainingType();
        tt.setId(1L);
        tt.setTrainingName(Specialization.GENERAL);

        AuthContext authContext = new AuthContext("John.Doe", "password123");
        when(trainerService.getByUsername("John.Doe")).thenReturn(existingTrainer);
        when(traineeService.getByUsername("John.Doe1")).thenReturn(existingTrainee);
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(tt));

        when(trainingRepository.save(any(Training.class))).thenAnswer(invocation -> {
            Training training = invocation.getArgument(0);
            training.setTrainingId(1L);
            return training;
        });

        trainingService.createTraining(trainingData);

        verify(trainerMicroserviceClient, times(1)).addTrainerHours(any());

        ArgumentCaptor<Training> trainingCaptor = ArgumentCaptor.forClass(Training.class);
        verify(trainingRepository).save(trainingCaptor.capture());
        Training capturedTraining = trainingCaptor.getValue();

        assertEquals(existingTrainee, capturedTraining.getTrainee());
        assertTrue(existingTrainee.getCurrentTrainings().contains(capturedTraining));

        assertEquals(existingTrainer, capturedTraining.getTrainer());
        assertTrue(existingTrainer.getCurrentTrainings().contains(capturedTraining));

        assertEquals(trainingData.trainingName(), capturedTraining.getTrainingName());
        assertEquals(trainingData.trainingTypeId(), capturedTraining.getTrainingType().getId());
        assertEquals(trainingData.trainingDuration(), capturedTraining.getTrainingDuration());
        assertEquals(trainingData.trainingDate(), capturedTraining.getTrainingDate());
    }

    @Test
    void testGetTrainingFound() {
        trainingData = new TrainingData(
                "user1",
                "user2",
                "Morning Session",
                1L,
                LocalDateTime.of(2025, 10, 31, 10,30),
                60
        );
        AuthContext authContext = new AuthContext("John.Doe", "pass");

        Training mockTraining = new Training();

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(mockTraining));

        Training result = trainingService.getTraining(1L);

        assertEquals(mockTraining, result);
    }

    @Test
    void testGetTrainingNotFound() {
        when(trainingRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingService.getTraining(2L));

        verify(trainingRepository, times(1)).findById(any(Long.class));
    }

    @Test
    void testDeleteTrainingTrainerNotFoundThrowsEntityNotFound() {
        String trainerUsername = "trainer1";
        String traineeUsername = "trainee1";
        LocalDateTime date = LocalDateTime.of(2026, 1, 31, 10, 0);

        when(trainerService.getByUsername(trainerUsername))
                .thenThrow(new EntityNotFoundException("Trainer not found"));

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trainingService.deleteTraining(traineeUsername, trainerUsername, date));

        assertTrue(ex.getMessage().contains("Trainer not found"));
        verifyNoInteractions(traineeService, trainingRepository, trainerMicroserviceClient);
    }

    @Test
    void testDeleteTrainingTraineeNotFoundThrowsEntityNotFound() {
        String trainerUsername = "trainer1";
        String traineeUsername = "trainee1";
        LocalDateTime date = LocalDateTime.of(2026, 1, 31, 10, 0);
        Trainer trainer = new Trainer();
        trainer.setUsername(trainerUsername);

        when(trainerService.getByUsername(trainerUsername))
                .thenReturn(trainer);
        when(traineeService.getByUsername(traineeUsername))
                .thenThrow(new EntityNotFoundException("Trainee not found"));

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trainingService.deleteTraining(traineeUsername, trainerUsername, date));

        assertTrue(ex.getMessage().contains("Trainee not found"));
        verifyNoInteractions(trainingRepository, trainerMicroserviceClient);
    }

    @Test
    void testDeleteTraining_trainingNotFound_throwsEntityNotFound() {
        String trainerUsername = "trainer1";
        String traineeUsername = "trainee1";
        LocalDateTime date = LocalDateTime.of(2026, 1, 31, 10, 0);

        Trainer trainer = new Trainer();
        trainer.setUsername(trainerUsername);
        Trainee trainee = new Trainee();
        trainee.setUsername(traineeUsername);

        when(trainerService.getByUsername(trainerUsername))
                .thenReturn(trainer);
        when(traineeService.getByUsername(traineeUsername))
                .thenReturn(trainee);
        when(trainingRepository.findByTraineeAndTrainerAndTrainingDate(trainee, trainer, date))
                .thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trainingService.deleteTraining(traineeUsername, trainerUsername, date));

        assertTrue(ex.getMessage().contains("Training with trainee"));
        verifyNoInteractions(trainerMicroserviceClient);
    }

    @Test
    void testDeleteTraining_successfulDeletion() {
        String trainerUsername = "trainer1";
        String traineeUsername = "trainee1";
        LocalDateTime date = LocalDateTime.of(2026, 1, 31, 10, 0);

        Trainer trainer = new Trainer();
        trainer.setUsername(trainerUsername);
        trainer.setCurrentTrainings(new ArrayList<>());

        Trainee trainee = new Trainee();
        trainee.setUsername(traineeUsername);
        trainee.setCurrentTrainings(new ArrayList<>());

        Training training = new Training();
        training.setTrainer(trainer);
        training.setTrainee(trainee);
        training.setTrainingDate(date);

        trainer.getCurrentTrainings().add(training);
        trainee.getCurrentTrainings().add(training);

        when(trainerService.getByUsername(trainerUsername))
                .thenReturn(trainer);
        when(traineeService.getByUsername(traineeUsername))
                .thenReturn(trainee);
        when(trainingRepository.findByTraineeAndTrainerAndTrainingDate(trainee, trainer, date))
                .thenReturn(Optional.of(training));

        trainingService.deleteTraining(traineeUsername, trainerUsername, date);

        assertFalse(trainer.getCurrentTrainings().contains(training));
        assertFalse(trainee.getCurrentTrainings().contains(training));

        verify(trainerMicroserviceClient).deleteTrainerHours(any());

        verify(trainingRepository).delete(training);
    }
}
