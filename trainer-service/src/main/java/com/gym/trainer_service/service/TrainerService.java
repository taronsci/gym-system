package com.gym.trainer_service.service;

import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_service.mapper.SummaryMapper;
import com.gym.trainer_service.model.Trainer;
import com.gym.trainer_service.model.TrainingSummary;
import com.gym.trainer_service.repository.TrainerRepository;
import com.gym.trainer_service.repository.TrainingSummaryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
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
    public void addTrainerSummary(TrainerHoursRequest trainerHoursRequest) {
        Trainer trainer = trainerRepository.findByTrainerUsername(trainerHoursRequest.trainerUsername())
                .orElseGet(() -> {
                    log.info("Creating trainer {} and adding to database", trainerHoursRequest.trainerUsername());
                    Trainer tr = SummaryMapper.toTrainer(trainerHoursRequest);
                    return trainerRepository.save(tr);
                });

        log.info("Attempting to update trainings summary for trainer {}, request {}", trainerHoursRequest.trainerUsername(), trainerHoursRequest);
        int updatedRows = trainingSummaryRepository.addMinutesToExistingTrainer(
                trainer,
                trainerHoursRequest.trainingDate().getYear(),
                trainerHoursRequest.trainingDate().getMonthValue(),
                trainerHoursRequest.trainingDuration());

        if (updatedRows == 0) {
            log.info("Creating new trainings summary for trainer {}", trainerHoursRequest.trainerUsername());
            TrainingSummary newEntry = SummaryMapper.toTrainingHours(trainerHoursRequest, trainer);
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
    public void deleteTrainerSummary(TrainerHoursRequest trainerHoursRequest) {
        Trainer trainer = getByUsername(trainerHoursRequest.trainerUsername());
        log.info("Deleting Trainer summary with username: {}", trainer.getTrainerUsername());

        TrainingSummary entry = trainingSummaryRepository
                .findByTrainerAndYearAndMonth(
                        trainer,
                        trainerHoursRequest.trainingDate().getYear(),
                        trainerHoursRequest.trainingDate().getMonthValue())
                .orElseThrow(() -> new EntityNotFoundException("Cannot update hours for a non-existent month"));

        int newTotal = entry.getMinutes() - trainerHoursRequest.trainingDuration();
        if (newTotal < 0) {
            throw new IllegalStateException("Resulting hours cannot be negative");
        }

        log.info("Setting Trainer {} Training summary", trainer.getTrainerUsername());
        entry.setMinutes(newTotal);
        trainingSummaryRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<TrainingMonthlyDurationResponse> getTrainerSummary(String trainerUsername) {
        Trainer trainer = getByUsername(trainerUsername);
        log.info("Fetching Trainer {} Trainings summary", trainerUsername);

        List<TrainingSummary> sum = trainingSummaryRepository.findByTrainer(trainer);

        log.info("Returning List<TrainingMonthlyDurationResponse> for Trainer with username = {}", trainer.getTrainerUsername());
        return SummaryMapper.toTrainingMonthlyDurationList(sum);
    }

}
