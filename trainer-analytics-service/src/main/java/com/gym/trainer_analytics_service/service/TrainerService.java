package com.gym.trainer_analytics_service.service;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.YearDataResponse;
import com.gym.trainer_analytics_service.mapper.SummaryMapper;
import com.gym.trainer_analytics_service.model.*;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.function.BiConsumer;

@Service
@Slf4j
public class TrainerService {

    private TrainerTrainingSummaryRepository repository;

    public TrainerService(TrainerTrainingSummaryRepository repository) {
        this.repository = repository;
    }

    public void addTrainerSummary(TrainerHoursAddRequest trainerHoursAddRequest) {
        log.info("Adding Trainer summary for trainer: {}", trainerHoursAddRequest.trainerUsername());
        TrainerTrainingSummary summary = repository.findByTrainerUsername(trainerHoursAddRequest.trainerUsername())
                .orElseGet(() -> {
                    log.info("Creating trainer summary for {}", trainerHoursAddRequest.trainerUsername());
                    return SummaryMapper.toTrainerTrainingSummary(trainerHoursAddRequest);
                });

        applyPerMonth(
                trainerHoursAddRequest.trainingDate(),
                trainerHoursAddRequest.trainingDuration(),
                ((yearMonth, minutes) ->
                        updateMonthValue(summary, yearMonth, minutes)));

        log.info("Saving trainer summary after add for {}", trainerHoursAddRequest.trainerUsername());
        repository.save(summary);
    }

    public void deleteTrainerSummary(TrainerHoursDeleteRequest trainerHoursDeleteRequest) {
        log.info("Deleting Trainer summary for trainer: {}", trainerHoursDeleteRequest.trainerUsername());
        TrainerTrainingSummary summary = getByUsername(trainerHoursDeleteRequest.trainerUsername());

        applyPerMonth(
                trainerHoursDeleteRequest.trainingDate(),
                -trainerHoursDeleteRequest.trainingDuration(),
                ((yearMonth, minutes) ->
                        updateMonthValue(summary, yearMonth, minutes)));

        log.info("Saving trainer summary after delete for {}", trainerHoursDeleteRequest.trainerUsername());
        repository.save(summary);
    }

    private void applyPerMonth(LocalDateTime start, int duration, BiConsumer<YearMonth, Integer> monthOperation) {
        int sign = Integer.signum(duration);
        LocalDateTime end = start.plusMinutes(Math.abs(duration));
        LocalDateTime temp = start;

        while (temp.isBefore(end)) {
            YearMonth currentMonth = YearMonth.from(temp);
            LocalDateTime endOfCurrentMonth = currentMonth.atEndOfMonth().plusDays(1).atStartOfDay();

            LocalDateTime boundary = end.isBefore(endOfCurrentMonth) ? end : endOfCurrentMonth;
            int minutes = (int) Duration.between(temp, boundary).toMinutes();

            monthOperation.accept(currentMonth, minutes * sign);

            temp = boundary;
        }
    }

    private void updateMonthValue(TrainerTrainingSummary summary, YearMonth date, int duration) {
        log.info("Attempting to update trainings summary for trainer {}, Year/Month {}, {} minutes", summary.getTrainerUsername(), date, duration);
        YearData yearData = summary.getTrainingHours().stream()
                .filter(y -> y.getYear() == date.getYear())
                .findFirst()
                .orElseGet(() -> {
                    YearData yd = new YearData();
                    yd.setYear(date.getYear());

                    summary.getTrainingHours().add(yd);
                    return yd;
                });

        MonthData monthData = yearData.getMonths().stream()
                .filter(m -> m.getMonth() == date.getMonthValue())
                .findFirst()
                .orElseGet(() -> {
                    MonthData md = new MonthData();
                    md.setMonth(date.getMonthValue());
                    md.setMinutes(0);

                    yearData.getMonths().add(md);
                    return md;
                });

        log.info("Trainings summary for trainer {}, YearData {}, MonthData {}", summary.getTrainerUsername(), yearData, monthData);
        monthData.setMinutes(monthData.getMinutes() + duration);

        if (monthData.getMinutes() == 0) {
            yearData.getMonths().remove(monthData);
            log.info("trainer {}, removed month", summary.getTrainerUsername());
        }
    }

    private TrainerTrainingSummary getByUsername(String trainerUsername) {
        log.info("Fetching Trainer with username: {}", trainerUsername);
        return repository.findByTrainerUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainer with username %s not found in storage", trainerUsername)));
    }

    public List<YearDataResponse> getTrainerSummary(String trainerUsername) {
        log.info("Fetching Trainer {} Trainings summary", trainerUsername);
        TrainerTrainingSummary sum = getByUsername(trainerUsername);

        log.info("Returning List<YearData> for Trainer with username = {}", trainerUsername);
        return SummaryMapper.toYearDataResponseList(sum);
    }
}
