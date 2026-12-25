package com.gym.trainer_analytics_service.service;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.YearDataResponse;
import com.gym.trainer_analytics_service.model.MonthData;
import com.gym.trainer_analytics_service.model.TrainerTrainingSummary;
import com.gym.trainer_analytics_service.model.YearData;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainerAnalyticsServiceTest {

    @Mock
    private TrainerTrainingSummaryRepository repository;

    @InjectMocks
    private TrainerAnalyticsService trainerAnalyticsService;

    @Test
    void testAddTrainerSummaryNewSummaryCreatesAndSaves() {
        String username = "John.Doe";
        TrainerHoursAddRequest addRequest = new TrainerHoursAddRequest(
                username,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 5, 31, 23, 30),
                90
        );

        when(repository.findByTrainerUsername(username)).thenReturn(Optional.empty());

        trainerAnalyticsService.addTrainerSummary(addRequest);

        ArgumentCaptor<TrainerTrainingSummary> captor = ArgumentCaptor.forClass(TrainerTrainingSummary.class);
        verify(repository).save(captor.capture());

        TrainerTrainingSummary saved = captor.getValue();
        assertEquals(username, saved.getTrainerUsername());

        assertEquals(1, saved.getTrainingHours().size());
        YearMonth may = YearMonth.of(2026, 5);
        YearMonth jun = YearMonth.of(2026, 6);

        int mayMinutes = saved.getTrainingHours().get(0).getMonths().stream()
                .filter(m -> m.getMonth() == may.getMonthValue())
                .findFirst().get().getMinutes();
        int junMinutes = saved.getTrainingHours().get(0).getMonths().stream()
                .filter(m -> m.getMonth() == jun.getMonthValue())
                .findFirst().get().getMinutes();

        assertEquals(30, mayMinutes);
        assertEquals(60, junMinutes);
    }

    @Test
    void testAddTrainerSummaryExistingSummaryUpdatesExisting() {
        String username = "John.Doe";
        TrainerHoursAddRequest addRequest = new TrainerHoursAddRequest(
                username,
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 5, 31, 23, 30),
                90
        );
        TrainerTrainingSummary existingSummary = new TrainerTrainingSummary();
        existingSummary.setTrainerUsername(username);
        when(repository.findByTrainerUsername(username)).thenReturn(Optional.of(existingSummary));

        trainerAnalyticsService.addTrainerSummary(addRequest);

        verify(repository).save(existingSummary);

        YearMonth may = YearMonth.of(2026, 5);
        YearMonth jun = YearMonth.of(2026, 6);

        int mayMinutes = existingSummary.getTrainingHours().get(0).getMonths().stream()
                .filter(m -> m.getMonth() == may.getMonthValue())
                .findFirst().get().getMinutes();
        int junMinutes = existingSummary.getTrainingHours().get(0).getMonths().stream()
                .filter(m -> m.getMonth() == jun.getMonthValue())
                .findFirst().get().getMinutes();

        assertEquals(30, mayMinutes);
        assertEquals(60, junMinutes);
    }

    @Test
    void testDeleteTrainerSummaryRemovesMinutesCorrectly() {
        String username = "John.Doe";
        TrainerHoursDeleteRequest deleteRequest = new TrainerHoursDeleteRequest(
                username,
                LocalDateTime.of(2026, 5, 31, 23, 30),
                90
        );
        TrainerTrainingSummary summary = new TrainerTrainingSummary();
        summary.setTrainerUsername(username);

        YearData yearData = new YearData();
        yearData.setYear(2026);

        MonthData may = new MonthData(); may.setMonth(5); may.setMinutes(30);
        MonthData jun = new MonthData(); jun.setMonth(6); jun.setMinutes(60);

        yearData.getMonths().add(may);
        yearData.getMonths().add(jun);

        summary.getTrainingHours().add(yearData);

        doReturn(Optional.of(summary)).when(repository).findByTrainerUsername(username);

        trainerAnalyticsService.deleteTrainerSummary(deleteRequest);

        verify(repository).save(summary);

        assertTrue(summary.getTrainingHours().get(0).getMonths().isEmpty());
    }

    @Test
    void testDeleteTrainerSummaryPartialMinutesRemovesOnlyCorrectly() {
        String username = "John.Doe";
        TrainerHoursDeleteRequest deleteRequest = new TrainerHoursDeleteRequest(
                username,
                LocalDateTime.of(2026, 5, 31, 23, 30),
                90
        );
        TrainerTrainingSummary summary = new TrainerTrainingSummary();
        summary.setTrainerUsername(username);

        YearData yearData = new YearData();
        yearData.setYear(2026);

        MonthData may = new MonthData(); may.setMonth(5); may.setMinutes(60);
        MonthData jun = new MonthData(); jun.setMonth(6); jun.setMinutes(120);

        yearData.getMonths().add(may);
        yearData.getMonths().add(jun);

        summary.getTrainingHours().add(yearData);


        doReturn(Optional.of(summary)).when(repository).findByTrainerUsername(username);

        trainerAnalyticsService.deleteTrainerSummary(deleteRequest);

        MonthData mayAfter = summary.getTrainingHours().get(0).getMonths().stream()
                .filter(m -> m.getMonth() == 5).findFirst().get();
        MonthData junAfter = summary.getTrainingHours().get(0).getMonths().stream()
                .filter(m -> m.getMonth() == 6).findFirst().get();

        assertEquals(30, mayAfter.getMinutes());
        assertEquals(60, junAfter.getMinutes());
    }

    @Test
    void testGetTrainerSummaryReturnsMappedList() {
        String username = "John.Doe";
        TrainerTrainingSummary mockSummary= new TrainerTrainingSummary();
        mockSummary.setTrainerUsername(username);

        when(repository.findByTrainerUsername(username))
                .thenReturn(java.util.Optional.of(mockSummary));

        List<YearDataResponse> result = trainerAnalyticsService.getTrainerSummary(username);

        verify(repository).findByTrainerUsername(username);

        assertNotNull(result);
    }

    @Test
    void testGetTrainerSummaryNoSummaryThrowsException() {
        String username = "John.Doe";
        when(repository.findByTrainerUsername(username))
                .thenReturn(java.util.Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerAnalyticsService.getTrainerSummary(username));

        verify(repository).findByTrainerUsername(username);
    }
}
