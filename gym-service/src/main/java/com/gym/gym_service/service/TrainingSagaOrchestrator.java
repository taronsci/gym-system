package com.gym.gym_service.service;

import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.mapper.TrainingMapper;
import com.gym.gym_service.messaging.TrainerAnalyticsSender;
import com.gym.gym_service.model.Training;
import com.gym.gym_service.model.TrainingStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class TrainingSagaOrchestrator {

    private final TrainingService trainingService;
    private final TrainerAnalyticsSender sender;

    public TrainingSagaOrchestrator(TrainingService trainingService,
                                    TrainerAnalyticsSender sender) {
        this.trainingService = trainingService;
        this.sender = sender;
    }

    public Training createTrainingSaga(TrainingData trainingData) {
        log.info("Orchestrator: creating Training with name {}", trainingData.trainingName());
        Training training = trainingService.createTraining(trainingData);

        try {
            sender.sendTrainerHours(TrainingMapper.toTrainerHoursRequest(training));
            trainingService.setTrainingStatus(training, TrainingStatus.CONFIRMED);
            log.info("Orchestrator: Training with UUID {} added successfully", training.getUuid());
        } catch (Exception e) {
            trainingService.setTrainingStatus(training, TrainingStatus.FAILED);
            log.error("Orchestrator: saga failed for training: {}", trainingData, e);
            throw e;
        }

        return training;
    }

    public void deleteTrainingSaga(UUID trainingUuid) {
        log.info("Orchestrator: Deleting Training with UUID {}", trainingUuid);
        Training training = trainingService.getTraining(trainingUuid);

        try {
            sender.sendDeleteTrainerHours(TrainingMapper.toTrainerHoursDeleteRequest(training));
            trainingService.deleteTraining(trainingUuid);
            log.info("Orchestrator: Training with UUID {} deleted successfully", trainingUuid);
        } catch (Exception e) {
            trainingService.setTrainingStatus(training, TrainingStatus.DELETED);
            log.error("Orchestrator: Failed to delete training with UUID {}: {}", trainingUuid, e.getMessage());
            throw e;
        }
    }

}
