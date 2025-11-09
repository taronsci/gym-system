package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dao.TrainingDAO;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingServiceTest {

    @Mock
    private TrainingDAO trainingDAO;

    @Mock
    private TrainerDAO trainerDAO;

    @Mock
    private TraineeDAO traineeDAO;

    @Mock
    private NumberGenerator numberGenerator;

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
                1L,
                101L,
                202L,
                "Morning Session",
                TrainingType.CARDIO,
                LocalDateTime.of(2025, 10, 31, 9, 0),
                Duration.ofMinutes(60)
        );

        Trainer existingTrainer = new Trainer();
        existingTrainer.setUserId(101L);
        existingTrainer.setFirstName("John");
        existingTrainer.setLastName("Doe");
        existingTrainer.setUsername("John.Doe");
        existingTrainer.setActive(true);
        when(trainerDAO.getTrainer(101L)).thenReturn(Optional.of(existingTrainer));

        Trainee existingTrainee = new Trainee();
        existingTrainee.setUserId(202L);
        existingTrainee.setFirstName("John");
        existingTrainee.setLastName("Doe");
        existingTrainee.setUsername("John.Doe");
        existingTrainee.setActive(true);
        when(traineeDAO.getTrainee(202L)).thenReturn(Optional.of(existingTrainee));

        trainingService.createTraining(trainingData);

        ArgumentCaptor<Training> trainingCaptor = ArgumentCaptor.forClass(Training.class);
        verify(traineeDAO).setTraining(eq(trainingData.traineeId()), trainingCaptor.capture());
        verify(trainerDAO).setTraining(eq(trainingData.trainerId()), trainingCaptor.capture());
        verify(trainingDAO).addTraining(trainingCaptor.capture());

        Training capturedTraining = trainingCaptor.getValue();

        assertEquals(trainingData.trainingName(), capturedTraining.getTrainingName());
        assertEquals(trainingData.trainingType(), capturedTraining.getTrainingType());
        assertEquals(trainingData.trainingDuration(), capturedTraining.getTrainingDuration());
        assertEquals(trainingData.trainingDate(), capturedTraining.getTrainingDate());
        assertEquals(trainingData.trainerId(), capturedTraining.getTrainerId());
        assertEquals(trainingData.traineeId(), capturedTraining.getTraineeId());
    }

    @Test
    void testGetTrainingFound() {
        trainingData = new TrainingData(
                1L,
                101L,
                202L,
                "Morning Session",
                TrainingType.CARDIO,
                LocalDateTime.of(2025, 10, 31, 9, 0),
                Duration.ofMinutes(60)
        );

        Training mockTraining = new Training();

        when(trainingDAO.getTraining(1L)).thenReturn(Optional.of(mockTraining));

        Optional<Training> result = trainingService.getTraining(1L);

        assertTrue(result.isPresent());
        assertEquals(mockTraining, result.get());
    }

    @Test
    void testGetTrainingNotFound() {
        long trainerId = 99L;
        long traineeId = 100L;
        when(trainingDAO.getTraining(any())).thenReturn(Optional.empty());

        Optional<Training> result = trainingService.getTraining(2L);

        assertTrue(result.isEmpty());
        verify(trainingDAO, times(1)).getTraining(any(Long.class));
    }
}
