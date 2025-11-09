package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dao.TrainingDAO;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class TrainingService {

    private TrainingDAO trainingDAO;
    private TrainerDAO trainerDAO;
    private TraineeDAO traineeDAO;
    private NumberGenerator numberGenerator;

    public TrainingService(TrainingDAO trainingDAO, TrainerDAO trainerDAO, TraineeDAO traineeDAO) {
        this.trainingDAO = trainingDAO;
        this.trainerDAO = trainerDAO;
        this.traineeDAO = traineeDAO;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    public Optional<Long> createTraining(TrainingData trainingData) {
        log.info("Creating training with name = {} ", trainingData.trainingName());

        Long trainerId = trainingData.trainerId();
        Long traineeId = trainingData.traineeId();

        if (trainerDAO.getTrainer(trainerId).isEmpty()) {
            log.info("There is no Trainer with id = {} ", trainerId);
            return Optional.empty();
        }
        if (traineeDAO.getTrainee(traineeId).isEmpty()) {
            log.info("There is no Trainee with id = {} ", traineeId);
            return Optional.empty();
        }

        Training newTraining = new Training();

        long id = numberGenerator.generateId();
        newTraining.setTrainingId(id);

        newTraining.setTraineeId(traineeId);
        newTraining.setTrainerId(trainerId);
        newTraining.setTrainingName(trainingData.trainingName());

        Optional.ofNullable(trainingData.trainingType())
                .ifPresent(newTraining::setTrainingType);

        newTraining.setTrainingDate(trainingData.trainingDate());
        newTraining.setTrainingDuration(trainingData.trainingDuration());

        traineeDAO.setTraining(traineeId, newTraining);
        trainerDAO.setTraining(trainerId, newTraining);
        log.info("Created training with name = {} ", trainingData.trainingName());

        trainingDAO.addTraining(newTraining);
        log.debug("Training added to storage with trainerId = {} and traineeId = {}", trainingData.trainerId(), trainingData.traineeId());

        return Optional.of(id);
    }

    public Optional<Training> getTraining(long trainingId) {
        log.info("Selecting training with trainingId = {}", trainingId);
        return trainingDAO.getTraining(trainingId);
    }
}
