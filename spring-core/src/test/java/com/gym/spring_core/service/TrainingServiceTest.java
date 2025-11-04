package com.gym.spring_core.service;
import com.gym.spring_core.dao.Pair;
import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dao.TrainingDAO;
import com.gym.spring_core.dto.TrainingDTO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.model.TrainingType;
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

    @InjectMocks
    private TrainingService trainingService;

    private TrainingDTO trainingDTO;

    @Test
    void testTrainingCreation() {
        trainingDTO = new TrainingDTO(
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

        trainingService.createTraining(trainingDTO);

        ArgumentCaptor<Training> trainingCaptor = ArgumentCaptor.forClass(Training.class);
        verify(traineeDAO).setTraining(eq(trainingDTO.traineeId()), trainingCaptor.capture());
        verify(trainerDAO).setTraining(eq(trainingDTO.trainerId()), trainingCaptor.capture());
        verify(trainingDAO).addTraining(trainingCaptor.capture());

        Training capturedTraining = trainingCaptor.getValue();

        assertEquals(trainingDTO.trainingName(), capturedTraining.getTrainingName());
        assertEquals(trainingDTO.trainingType(), capturedTraining.getTrainingType());
        assertEquals(trainingDTO.trainingDuration(), capturedTraining.getTrainingDuration());
        assertEquals(trainingDTO.trainingDate(), capturedTraining.getTrainingDate());
        assertEquals(trainingDTO.trainerId(), capturedTraining.getTrainerId());
        assertEquals(trainingDTO.traineeId(), capturedTraining.getTraineeId());
    }

    @Test
    void testGetTrainingFound() {
        trainingDTO = new TrainingDTO(
                101L,
                202L,
                "Morning Session",
                TrainingType.CARDIO,
                LocalDateTime.of(2025, 10, 31, 9, 0),
                Duration.ofMinutes(60)
        );

        long trainerId = 10L;
        long traineeId = 20L;
        Training mockTraining = new Training();
        Pair<Long> id = new Pair<>(trainerId, traineeId);

        when(trainingDAO.getTraining(id)).thenReturn(Optional.of(mockTraining));

        Optional<Training> result = trainingService.getTraining(trainerId, traineeId);

        assertTrue(result.isPresent());
        assertEquals(mockTraining, result.get());

        ArgumentCaptor<Pair<Long>> pairCaptor = ArgumentCaptor.forClass(Pair.class);
        verify(trainingDAO, times(1)).getTraining(pairCaptor.capture());

        Pair<Long> captured = pairCaptor.getValue();
        assertEquals(trainerId, captured.trainerId());
        assertEquals(traineeId, captured.traineeId());
    }

    @Test
    void testGetTrainingNotFound() {
        long trainerId = 99L;
        long traineeId = 100L;
        when(trainingDAO.getTraining(any())).thenReturn(Optional.empty());

        Optional<Training> result = trainingService.getTraining(trainerId, traineeId);

        assertTrue(result.isEmpty());
        verify(trainingDAO, times(1)).getTraining(any(Pair.class));
    }
}
