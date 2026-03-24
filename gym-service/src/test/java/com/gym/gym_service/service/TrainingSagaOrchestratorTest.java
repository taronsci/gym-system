package com.gym.gym_service.service;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.mapper.TrainingMapper;
import com.gym.gym_service.messaging.TrainerAnalyticsSender;
import com.gym.gym_service.model.Training;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingSagaOrchestratorTest {

    @Mock
    private TrainingService trainingService;

    @Mock
    private TrainerAnalyticsSender trainerClient;

    @Mock
    private TrainingData trainingData;

    @Mock
    private Training training;

    @InjectMocks
    private TrainingSagaOrchestrator trainingSagaOrchestrator;

    @Test
    void testCreateTrainingSagaSuccess() {
        when(trainingService.createTraining(trainingData))
                .thenReturn(training);

        try (MockedStatic<TrainingMapper> mapperMock = Mockito.mockStatic(TrainingMapper.class)) {
            TrainerHoursAddRequest request = mock(TrainerHoursAddRequest.class);
            mapperMock.when(() -> TrainingMapper.toTrainerHoursRequest(training))
                    .thenReturn(request);

            Training result = trainingSagaOrchestrator.createTrainingSaga(trainingData);

            assertEquals(training, result);

            verify(trainingService).createTraining(trainingData);
            verify(trainerClient).sendTrainerHours(request);
        }
    }

    @Test
    void testCreateTrainingSagaTrainerFailsMarksFailedAndRethrows() {
        when(trainingService.createTraining(trainingData))
                .thenReturn(training);

        RuntimeException failure = new RuntimeException("Trainer service down");

        try (MockedStatic<TrainingMapper> mapperMock =
                     Mockito.mockStatic(TrainingMapper.class)) {

            TrainerHoursAddRequest request = mock(TrainerHoursAddRequest.class);
            mapperMock.when(() -> TrainingMapper.toTrainerHoursRequest(training))
                    .thenReturn(request);

            doThrow(failure)
                    .when(trainerClient)
                    .sendTrainerHours(request);

            RuntimeException thrown = assertThrows(
                    RuntimeException.class,
                    () -> trainingSagaOrchestrator.createTrainingSaga(trainingData)
            );

            assertSame(failure, thrown);

            verify(trainingService).deleteTraining(training.getUuid());
        }
    }
    @Test
    void testDeleteTrainingSagaSuccessDeletesTraining() {
        try (MockedStatic<TrainingMapper> mapperMock = Mockito.mockStatic(TrainingMapper.class)) {
            UUID trainingUuid = UUID.randomUUID();
            when(trainingService.getTraining(trainingUuid)).thenReturn(training);

            TrainerHoursDeleteRequest request = mock(TrainerHoursDeleteRequest.class);

            mapperMock
                    .when(() -> TrainingMapper.toTrainerHoursDeleteRequest(training))
                    .thenReturn(request);

            trainingSagaOrchestrator.deleteTrainingSaga(trainingUuid);

            verify(trainingService).getTraining(trainingUuid);
            verify(trainerClient).sendDeleteTrainerHours(request);
            verify(trainingService).deleteTraining(trainingUuid);
        }
    }

    @Test
    void testDeleteTrainingSagaTrainerFailsMarksDeletedAndRethrows() {
        RuntimeException failure = new RuntimeException("Trainer deletion failed");

        try (MockedStatic<TrainingMapper> mapperMock = Mockito.mockStatic(TrainingMapper.class)) {
            UUID trainingUuid = UUID.randomUUID();
            when(trainingService.getTraining(trainingUuid)).thenReturn(training);

            TrainerHoursDeleteRequest request = mock(TrainerHoursDeleteRequest.class);

            mapperMock
                    .when(() -> TrainingMapper.toTrainerHoursDeleteRequest(training))
                    .thenReturn(request);

            doThrow(failure)
                    .when(trainerClient)
                    .sendDeleteTrainerHours(request);

            RuntimeException thrown = assertThrows(
                    RuntimeException.class,
                    () -> trainingSagaOrchestrator.deleteTrainingSaga(trainingUuid)
            );

            assertSame(failure, thrown);

            verify(trainingService, never())
                    .deleteTraining(trainingUuid);
        }
    }
}
