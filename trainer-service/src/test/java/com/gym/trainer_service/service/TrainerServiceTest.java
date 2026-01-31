package com.gym.trainer_service.service;

import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_service.mapper.SummaryMapper;
import com.gym.trainer_service.model.Trainer;
import com.gym.trainer_service.model.TrainingSummary;
import com.gym.trainer_service.repository.TrainerRepository;
import com.gym.trainer_service.repository.TrainingSummaryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainerServiceTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingSummaryRepository trainingSummaryRepository;

    @InjectMocks
    private TrainerService trainerService;

    @Captor
    private ArgumentCaptor<Trainer> trainerCaptor;

    @Captor
    private ArgumentCaptor<TrainingSummary> summaryCaptor;

    @Test
    void testAddTrainerSummaryExistingTrainerExistingSummaryUpdatesSummary() {
        String trainerUsername = "John.Doe";
        TrainerHoursRequest request = new TrainerHoursRequest(
                trainerUsername,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 1, 10, 10, 0),
                60
        );

        Trainer existingTrainer = new Trainer();
        existingTrainer.setTrainerUsername(trainerUsername);

        when(trainerRepository.findByTrainerUsername(trainerUsername))
                .thenReturn(Optional.of(existingTrainer));
        when(trainingSummaryRepository.addMinutesToExistingTrainer(existingTrainer, 2026, 1, 60))
                .thenReturn(1);

        trainerService.addTrainerSummary(request);

        verify(trainerRepository, never()).save(any());
        verify(trainingSummaryRepository).addMinutesToExistingTrainer(existingTrainer, 2026, 1, 60);
        verify(trainingSummaryRepository, never()).save(any());
    }

    @Test
    void testAddTrainerSummaryExistingTrainerNoExistingSummaryCreatesSummary() {
        String trainerUsername = "John.Doe";
        TrainerHoursRequest request = new TrainerHoursRequest(
                trainerUsername,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 1, 10, 10, 0),
                60
        );

        Trainer existingTrainer = new Trainer();
        existingTrainer.setTrainerUsername(trainerUsername);

        when(trainerRepository.findByTrainerUsername(trainerUsername))
                .thenReturn(Optional.of(existingTrainer));
        when(trainingSummaryRepository.addMinutesToExistingTrainer(existingTrainer, 2026, 1, 60))
                .thenReturn(0);

        trainerService.addTrainerSummary(request);

        verify(trainerRepository, never()).save(any());
        verify(trainingSummaryRepository).addMinutesToExistingTrainer(existingTrainer, 2026, 1, 60);
        verify(trainingSummaryRepository).save(any());
    }

    @Test
    void testAddTrainerSummaryNewTrainerCreatesTrainerAndSummary() {
        String trainerUsername = "John.Doe";
        TrainerHoursRequest request = new TrainerHoursRequest(
                trainerUsername,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 2, 10, 10, 0),
                90
        );

        Trainer newTrainer = new Trainer();
        newTrainer.setTrainerUsername(trainerUsername);

        when(trainerRepository.findByTrainerUsername(trainerUsername))
                .thenReturn(Optional.empty());
        when(trainerRepository.save(any(Trainer.class)))
                .thenReturn(newTrainer);
        when(trainingSummaryRepository.addMinutesToExistingTrainer(newTrainer, 2026, 2, 90))
                .thenReturn(0);

        trainerService.addTrainerSummary(request);

        verify(trainerRepository).save(trainerCaptor.capture());
        assertEquals(trainerUsername, trainerCaptor.getValue().getTrainerUsername());

        verify(trainingSummaryRepository).addMinutesToExistingTrainer(newTrainer, 2026, 2, 90);
        verify(trainingSummaryRepository).save(any());
    }

    @Test
    void testDeleteTrainerSummaryTrainerNotFoundThrowsEntityNotFound() {
        String trainerUsername = "John.Doe";
        TrainerHoursRequest request = new TrainerHoursRequest(
                trainerUsername,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 1, 31, 10, 0),
                60
        );

        Trainer trainer = new Trainer();
        trainer.setTrainerUsername(trainerUsername);

        when(trainerRepository.findByTrainerUsername(trainerUsername)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trainerService.deleteTrainerSummary(request));

        assertTrue(ex.getMessage().contains("Trainer with username John.Doe not found"));
    }

    @Test
    void testDeleteTrainerSummarySummaryNotFoundThrowsEntityNotFound() {
        String trainerUsername = "John.Doe";
        TrainerHoursRequest request = new TrainerHoursRequest(
                trainerUsername,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 1, 31, 10, 0),
                60
        );

        Trainer trainer = new Trainer();
        trainer.setTrainerUsername(trainerUsername);

        when(trainerRepository.findByTrainerUsername(trainerUsername)).thenReturn(Optional.of(trainer));
        when(trainingSummaryRepository.findByTrainerAndYearAndMonth(trainer, 2026, 1))
                .thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trainerService.deleteTrainerSummary(request));

        assertTrue(ex.getMessage().contains("Cannot update hours for a non-existent month"));
    }

    @Test
    void testDeleteTrainerSummaryResultingMinutesNegativeThrowsIllegalState() {
        String trainerUsername = "John.Doe";
        TrainerHoursRequest request = new TrainerHoursRequest(
                trainerUsername,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 1, 31, 10, 0),
                100
        );

        Trainer trainer = new Trainer();
        trainer.setTrainerUsername(trainerUsername);

        TrainingSummary summary = new TrainingSummary();
        summary.setMinutes(60);

        when(trainerRepository.findByTrainerUsername(trainerUsername)).thenReturn(Optional.of(trainer));
        when(trainingSummaryRepository.findByTrainerAndYearAndMonth(trainer, 2026, 1))
                .thenReturn(Optional.of(summary));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> trainerService.deleteTrainerSummary(request));

        assertEquals("Resulting hours cannot be negative", ex.getMessage());
    }

    @Test
    void testDeleteTrainerSummarySuccessfullyReducesMinutes() {
        String trainerUsername = "John.Doe";
        TrainerHoursRequest request = new TrainerHoursRequest(
                trainerUsername,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 1, 31, 10, 0),
                30
        );

        Trainer trainer = new Trainer();
        trainer.setTrainerUsername(trainerUsername);

        TrainingSummary summary = new TrainingSummary();
        summary.setMinutes(60);

        when(trainerRepository.findByTrainerUsername(trainerUsername)).thenReturn(Optional.of(trainer));
        when(trainingSummaryRepository.findByTrainerAndYearAndMonth(trainer, 2026, 1))
                .thenReturn(Optional.of(summary));

        trainerService.deleteTrainerSummary(request);

        verify(trainingSummaryRepository).save(summaryCaptor.capture());
        assertEquals(30, summaryCaptor.getValue().getMinutes());
    }

    @Test
    void testGetTrainerSummaryTrainerNotFoundThrowsEntityNotFound() {
        String trainerUsername = "John.Doe";
        when(trainerRepository.findByTrainerUsername(trainerUsername)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trainerService.getTrainerSummary(trainerUsername));

        assertTrue(ex.getMessage().contains("Trainer with username John.Doe not found"));
    }

    @Test
    void testGetTrainerSummaryTrainerFoundNoSummariesReturnsEmptyList() {
        String trainerUsername = "John.Doe";
        Trainer trainer = new Trainer();
        trainer.setTrainerUsername(trainerUsername);

        when(trainerRepository.findByTrainerUsername(trainerUsername))
                .thenReturn(Optional.of(trainer));
        when(trainingSummaryRepository.findByTrainer(trainer))
                .thenReturn(new ArrayList<>());

        try (MockedStatic<SummaryMapper> mockedMapper = mockStatic(SummaryMapper.class)) {
            mockedMapper.when(() -> SummaryMapper.toTrainingMonthlyDurationList(anyList()))
                    .thenReturn(List.of());

            List<TrainingMonthlyDurationResponse> result =
                    trainerService.getTrainerSummary(trainerUsername);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void testGetTrainerSummaryTrainerFoundWithSummariesReturnsMappedList() {
        String trainerUsername = "John.Doe";
        Trainer trainer = new Trainer();
        trainer.setTrainerUsername(trainerUsername);

        TrainingSummary summary = new TrainingSummary();
        summary.setMinutes(60);

        List<TrainingSummary> summaries = List.of(summary);

        when(trainerRepository.findByTrainerUsername(trainerUsername))
                .thenReturn(Optional.of(trainer));
        when(trainingSummaryRepository.findByTrainer(trainer))
                .thenReturn(summaries);

        TrainingMonthlyDurationResponse mappedResponse = new TrainingMonthlyDurationResponse(2026, 1, 60);
        try (MockedStatic<SummaryMapper> mockedMapper = mockStatic(SummaryMapper.class)) {
            mockedMapper.when(() -> SummaryMapper.toTrainingMonthlyDurationList(summaries))
                    .thenReturn(List.of(mappedResponse));

            List<TrainingMonthlyDurationResponse> result =
                    trainerService.getTrainerSummary(trainerUsername);

            assertNotNull(result);
            assertEquals(1, result.size());

            TrainingMonthlyDurationResponse resp = result.get(0);
            assertEquals(2026, resp.year());
            assertEquals(1, resp.month());
            assertEquals(60, resp.durationMinutes());
        }
    }
}
