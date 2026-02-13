package com.gym.trainer_analytics_service.service;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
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

import java.util.List;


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
        Trainer trainer = trainerRepository.findByTrainerUsername(trainerHoursAddRequest.trainerUsername())
                .orElseGet(() -> {
                    log.info("Creating trainer {} and adding to database", trainerHoursAddRequest.trainerUsername());
                    Trainer tr = SummaryMapper.toTrainer(trainerHoursAddRequest);
                    return trainerRepository.save(tr);
                });

        log.info("Attempting to update trainings summary for trainer {}, request {}", trainerHoursAddRequest.trainerUsername(), trainerHoursAddRequest);
        int updatedRows = trainingSummaryRepository.addMinutesToExistingTrainer(
                trainer,
                trainerHoursAddRequest.trainingDate().getYear(),
                trainerHoursAddRequest.trainingDate().getMonthValue(),
                trainerHoursAddRequest.trainingDuration());

        if (updatedRows == 0) {
            log.info("Creating new trainings summary for trainer {}", trainerHoursAddRequest.trainerUsername());
            TrainingSummary newEntry = SummaryMapper.toTrainingHours(trainerHoursAddRequest, trainer);
            trainingSummaryRepository.save(newEntry);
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
        Trainer trainer = getByUsername(trainerHoursDeleteRequest.trainerUsername());
        log.info("Deleting Trainer summary with username: {}", trainer.getTrainerUsername());

        TrainingSummary entry = trainingSummaryRepository
                .findByTrainerAndYearAndMonth(
                        trainer,
                        trainerHoursDeleteRequest.trainingDate().getYear(),
                        trainerHoursDeleteRequest.trainingDate().getMonthValue())
                .orElseThrow(() -> new IllegalStateException("Cannot update hours for a non-existent month"));

        int newTotal = entry.getMinutes() - trainerHoursDeleteRequest.trainingDuration();

        log.info("Setting Trainer {} Training summary", trainer.getTrainerUsername());
        entry.setMinutes(newTotal);
        trainingSummaryRepository.save(entry);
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
