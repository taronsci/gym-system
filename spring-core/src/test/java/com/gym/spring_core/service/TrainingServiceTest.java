package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;

import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingServiceTest {

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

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
                "John.Doe",
                "John.Doe",
                "Morning Session",
                1L,
                LocalDate.of(2025, 10, 31),
                (short) 60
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
        existingTrainee.setUsername("John.Doe");
        existingTrainee.setPassword("password123");
        existingTrainee.setIsActive(true);

        TrainingType tt = new TrainingType();
        tt.setId(1L);
        tt.setTrainingName(Specialization.GENERAL);

        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(existingTrainer));
        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(existingTrainee));
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(tt));

        AuthContext authContext = new AuthContext("John.Doe", "password123");

        when(trainingRepository.save(any(Training.class))).thenAnswer(invocation -> {
            Training training = invocation.getArgument(0);
            training.setTrainingId(1L);
            return training;
        });

        trainingService.createTraining(trainingData, authContext);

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
//        assertEquals(trainingData.trainerId(), capturedTraining.getTrainer().getUserId());
//        assertEquals(trainingData.traineeId(), capturedTraining.getTrainee().getUserId());
    }

    @Test
    void testGetTrainingFound() {
        trainingData = new TrainingData(
                "user1",
                "user2",
                "Morning Session",
                1L, //TrainingType.CARDIO,
                LocalDate.of(2025, 10, 31),
                (short) 60
        );

        Training mockTraining = new Training();

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(mockTraining));

        Training result = trainingService.getTraining(1L);

        assertEquals(mockTraining, result);
    }

    @Test
    void testGetTrainingNotFound() {
        long trainerId = 99L;
        long traineeId = 100L;
        when(trainingRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingService.getTraining(2L));

        verify(trainingRepository, times(1)).findById(any(Long.class));
    }
}
