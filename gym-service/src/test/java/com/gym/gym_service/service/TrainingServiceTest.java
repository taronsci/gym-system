package com.gym.gym_service.service;


import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.messaging.TrainerAnalyticsSender;
import com.gym.gym_service.exception.TrainingOverlapException;
import com.gym.gym_service.model.*;
import com.gym.gym_service.repository.TrainingRepository;
import com.gym.gym_service.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class  TrainingServiceTest {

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
    private TrainerAnalyticsSender trainerAnalyticsSender;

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

        when(trainerService.getByUsername("John.Doe")).thenReturn(existingTrainer);
        when(traineeService.getByUsername("John.Doe1")).thenReturn(existingTrainee);
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(tt));

        when(trainingRepository.save(any(Training.class))).thenAnswer(invocation -> {
            Training training = invocation.getArgument(0);
            training.setTrainingId(1L);
            return training;
        });

        trainingService.createTraining(trainingData);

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
    void testCreateTrainingThrowsExceptionWhenOverlap() {
        String traineeUsername = "Alice.Smith";
        LocalDateTime start = LocalDateTime.of(2026, 3, 5, 10, 0);
        LocalDateTime end = start.plusMinutes(60);

        Trainee trainee = mock(Trainee.class);
        when(trainee.getUserId()).thenReturn(1L);
        when(trainee.getUsername()).thenReturn(traineeUsername);

        when(traineeService.getByUsername(traineeUsername)).thenReturn(trainee);
        when(trainerService.getByUsername(anyString())).thenReturn(mock(Trainer.class));

        when(trainingRepository.countOverlappingTrainingsForTrainee(1L, start, end)).thenReturn(1);

        TrainingData data = new TrainingData(
                "tr.tr",
                traineeUsername,
                "training1",
                1L,
                start,
                60);

        TrainingOverlapException ex = assertThrows(
                TrainingOverlapException.class,
                () -> trainingService.createTraining(data)
        );
        String exceptionMessage = String.format("Trainee %s already has a training during this time", traineeUsername);
        assertEquals(exceptionMessage, ex.getMessage());
    }

    @Test
    void testCreateTrainingDoesNotThrowWhenNoOverlap() {
        LocalDateTime start = LocalDateTime.of(2026, 3, 5, 10, 0);
        LocalDateTime end = start.plusMinutes(60);

        Trainer existingTrainer = new Trainer();
        existingTrainer.setUserId(101L);
        existingTrainer.setUsername("John.Doe");
        existingTrainer.setCurrentTrainings(new ArrayList<>());

        Trainee existingTrainee = new Trainee();
        long traineeId = 202L;
        existingTrainee.setUserId(traineeId);
        existingTrainee.setUsername("John.Doe1");
        existingTrainee.setCurrentTrainings(new ArrayList<>());

        when(traineeService.getByUsername("John.Doe1")).thenReturn(existingTrainee);
        when(trainerService.getByUsername("John.Doe")).thenReturn(existingTrainer);

        when(trainingRepository.countOverlappingTrainingsForTrainee(traineeId, start, end)).thenReturn(0);
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(mock(TrainingType.class)));
        when(trainingRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        TrainingData data = new TrainingData(
                "John.Doe",
                "John.Doe1",
                "training1",
                1L,
                start,
                60
                );

        assertDoesNotThrow(() -> trainingService.createTraining(data));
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
    void testDeleteTrainingTrainingNotFoundThrowsEntityNotFound() {
        UUID uuid = UUID.randomUUID();

        when(trainingRepository.findByUuid(uuid))
                .thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trainingService.deleteTraining(uuid));

        assertTrue(ex.getMessage().contains("Training with uuid"));
        verifyNoInteractions(trainerAnalyticsSender);
    }

    @Test
    void testDeleteTrainingSuccessfulDeletion() {
        String trainerUsername = "trainer1";
        String traineeUsername = "trainee1";
        LocalDateTime date = LocalDateTime.of(2026, 1, 31, 10, 0);

        UUID uuid = UUID.randomUUID();
        Trainer trainer = new Trainer();
        trainer.setUsername(trainerUsername);
        trainer.setCurrentTrainings(new ArrayList<>());

        Trainee trainee = new Trainee();
        trainee.setUsername(traineeUsername);
        trainee.setCurrentTrainings(new ArrayList<>());

        Training training = new Training();
        training.setUuid(uuid);
        training.setTrainer(trainer);
        training.setTrainee(trainee);
        training.setTrainingDate(date);

        trainer.getCurrentTrainings().add(training);
        trainee.getCurrentTrainings().add(training);

        when(trainingRepository.findByUuid(uuid))
                .thenReturn(Optional.of(training));

        trainingService.deleteTraining(uuid);

        assertFalse(trainer.getCurrentTrainings().contains(training));
        assertFalse(trainee.getCurrentTrainings().contains(training));

        verifyNoInteractions(trainerAnalyticsSender);

        verify(trainingRepository).delete(training);
    }
}
