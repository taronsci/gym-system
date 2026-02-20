package com.gym.trainer_analytics_service.service;

import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_analytics_service.mapper.SummaryMapper;
import com.gym.trainer_analytics_service.model.Trainer;
import com.gym.trainer_analytics_service.model.TrainingSummary;
import com.gym.trainer_analytics_service.repository.TrainerRepository;
import com.gym.trainer_analytics_service.repository.TrainingSummaryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.function.BiConsumer;


@Slf4j
@Service
public class TrainerService {

    private TrainerRepository trainerRepository;
    private TrainingSummaryRepository trainingSummaryRepository;

    public TrainerService(TrainerRepository trainerRepository,
                          TrainingSummaryRepository trainingSummaryRepository) {
        this.trainerRepository = trainerRepository;
        this.trainingSummaryRepository = trainingSummaryRepository;
    }

    @Transactional
    public void addTrainerSummary(TrainerHoursAddRequest trainerHoursAddRequest) {
        log.info("Adding Trainer summary for trainer: {}", trainerHoursAddRequest.trainerUsername());
        Trainer trainer = trainerRepository.findByTrainerUsername(trainerHoursAddRequest.trainerUsername())
                .orElseGet(() -> {
                    log.info("Creating trainer {} and adding to database", trainerHoursAddRequest.trainerUsername());
                    Trainer tr = SummaryMapper.toTrainer(trainerHoursAddRequest);
                    return trainerRepository.save(tr);
                });

        applyPerMonth(trainerHoursAddRequest.trainingDate(),
                trainerHoursAddRequest.trainingDuration(),
                ((yearMonth, minutes) ->
                        addMinutes(trainer, yearMonth, minutes))
        );
    }

    private void addMinutes(Trainer trainer,
                            YearMonth yearMonth,
                            int duration) {
        log.info("Attempting to update trainings summary for trainer {}, Year/Month {}, {} minutes", trainer.getTrainerUsername(), yearMonth, duration);
        int updatedRows = trainingSummaryRepository.addMinutesToExistingTrainer(
                trainer,
                yearMonth.getYear(),
                yearMonth.getMonthValue(),
                duration);

        if (updatedRows == 0) {
            log.info("Creating new trainings summary for trainer {}", trainer.getTrainerUsername());
            TrainingSummary newEntry = SummaryMapper.toTrainingHours(yearMonth.getYear(), yearMonth.getMonthValue(), duration, trainer);
            trainingSummaryRepository.save(newEntry);
        }
    }

    private void subtractMinutes(Trainer trainer,
                                 YearMonth yearMonth,
                                 int duration) {
        log.info("Attempting to delete trainings summary for trainer {}, Year/Month {}, {} minutes", trainer.getTrainerUsername(), yearMonth, duration);
        TrainingSummary entry = trainingSummaryRepository
                .findByTrainerAndYearAndMonth(
                        trainer,
                        yearMonth.getYear(),
                        yearMonth.getMonthValue())
                .orElseThrow(() -> new IllegalStateException("Cannot delete hours for a non-existent month"));

        int newTotal = entry.getMinutes() - duration;

        log.info("Setting Trainer {} Training summary", trainer.getTrainerUsername());
        entry.setMinutes(newTotal);
        trainingSummaryRepository.save(entry);
    }

    private void applyPerMonth(LocalDateTime start, int duration, BiConsumer<YearMonth, Integer> monthOperation) {
        LocalDateTime end = start.plusMinutes(duration);
        LocalDateTime temp = start;

        while (temp.isBefore(end)) {
            YearMonth currentMonth = YearMonth.from(temp);
            LocalDateTime endOfCurrentMonth = currentMonth.atEndOfMonth().plusDays(1).atStartOfDay();

            LocalDateTime boundary = end.isBefore(endOfCurrentMonth) ? end : endOfCurrentMonth;
            int minutes = (int) Duration.between(temp, boundary).toMinutes();

            monthOperation.accept(currentMonth, minutes);

            temp = boundary;
        }
    }

    @Transactional(readOnly = true)
    private Trainer getByUsername(String trainerUsername) {
        log.info("Fetching Trainer with username: {}", trainerUsername);
        return trainerRepository.findByTrainerUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainer with username %s not found in storage", trainerUsername)));
    }

    @Transactional
    public void deleteTrainerSummary(TrainerHoursDeleteRequest trainerHoursDeleteRequest) {
        log.info("Deleting Trainer summary for trainer: {}", trainerHoursDeleteRequest.trainerUsername());
        Trainer trainer = getByUsername(trainerHoursDeleteRequest.trainerUsername());

        applyPerMonth(trainerHoursDeleteRequest.trainingDate(),
                trainerHoursDeleteRequest.trainingDuration(),
                ((yearMonth, minutes) ->
                        subtractMinutes(trainer, yearMonth, minutes))
        );
    }

    @Transactional(readOnly = true, noRollbackFor = EntityNotFoundException.class)//?
    public List<TrainingMonthlyDurationResponse> getTrainerSummary(String trainerUsername) {
        Trainer trainer = getByUsername(trainerUsername);
        log.info("Fetching Trainer {} Trainings summary", trainerUsername);

        List<TrainingSummary> sum = trainingSummaryRepository.findByTrainer(trainer);

        log.info("Returning List<TrainingMonthlyDurationResponse> for Trainer with username = {}", trainer.getTrainerUsername());
        return SummaryMapper.toTrainingMonthlyDurationList(sum);
    }

}
