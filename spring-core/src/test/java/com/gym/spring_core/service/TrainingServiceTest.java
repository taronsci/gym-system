package com.gym.spring_core.service;
import com.gym.spring_core.dao.Pair;
import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dao.TrainingDAO;
import com.gym.spring_core.dto.TrainingDTO;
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

    @InjectMocks
    private TrainingService trainingService;

    private TrainingDTO trainingDTO;

    @BeforeEach
    void setUp() {
        trainingDTO = new TrainingDTO(
                101L,                                  // traineeId
                202L,                                  // trainerId
                "Morning Session",                     // trainingName
                TrainingType.CARDIO,                   // trainingType (example enum value)
                LocalDateTime.of(2025, 10, 31, 9, 0),  // trainingDate
                Duration.ofMinutes(60)                 // trainingDuration
        );
    }

    @Test
    void createTraining_ShouldPopulateAndCallDAOsCorrectly() {
        // Act
        trainingService.createTraining(trainingDTO);

        // Assert
        // Capture the Training object passed to DAOs
        ArgumentCaptor<Training> trainingCaptor = ArgumentCaptor.forClass(Training.class);
        verify(traineeDAO).setTraining(eq(trainingDTO.traineeId()), trainingCaptor.capture());
        verify(trainerDAO).setTraining(eq(trainingDTO.trainerId()), any(Training.class));
        verify(trainingDAO).addTraining(any(Training.class));

        Training capturedTraining = trainingCaptor.getValue();

        assertEquals(trainingDTO.trainingName(), capturedTraining.getTrainingName());
        assertEquals(trainingDTO.trainingType(), capturedTraining.getTrainingType());
        assertEquals(trainingDTO.trainingDuration(), capturedTraining.getTrainingDuration());
        assertEquals(trainingDTO.trainingDate(), capturedTraining.getTrainingDate());
        assertEquals(trainingDTO.trainerId(), capturedTraining.getTrainerId());
        assertEquals(trainingDTO.traineeId(), capturedTraining.getTraineeId());

        // Verify method call counts
        verify(traineeDAO, times(1)).setTraining(anyLong(), any(Training.class));
        verify(trainerDAO, times(1)).setTraining(anyLong(), any(Training.class));
        verify(trainingDAO, times(1)).addTraining(any(Training.class));
    }

    @Test
    void selectTraining_ShouldReturnTraining_WhenFound() {
        // Arrange
        long trainerId = 10L;
        long traineeId = 20L;
        Training mockTraining = new Training();
        Pair<Long> id = new Pair<>(trainerId, traineeId);

        when(trainingDAO.getTraining(any(Pair.class))).thenReturn(Optional.of(mockTraining));

        // Act
        Optional<Training> result = trainingService.selectTraining(trainerId, traineeId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockTraining, result.get());

        ArgumentCaptor<Pair<Long>> pairCaptor = ArgumentCaptor.forClass(Pair.class);
        verify(trainingDAO, times(1)).getTraining(pairCaptor.capture());

        Pair<Long> captured = pairCaptor.getValue();
        assertEquals(trainerId, captured.trainerId());
        assertEquals(traineeId, captured.traineeId());
    }

    @Test
    void selectTraining_ShouldReturnEmpty_WhenNotFound() {
        // Arrange
        long trainerId = 99L;
        long traineeId = 100L;
        when(trainingDAO.getTraining(any())).thenReturn(Optional.empty());

        // Act
        Optional<Training> result = trainingService.selectTraining(trainerId, traineeId);

        // Assert
        assertTrue(result.isEmpty());
        verify(trainingDAO, times(1)).getTraining(any(Pair.class));
    }
}
