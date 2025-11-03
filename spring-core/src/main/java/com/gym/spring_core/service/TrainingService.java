package com.gym.spring_core.service;

import com.gym.spring_core.dao.Pair;
import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dao.TrainingDAO;
import com.gym.spring_core.dto.TrainingDTO;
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

    @Autowired
    public TrainingService(TrainingDAO trainingDAO, TrainerDAO trainerDAO, TraineeDAO traineeDAO){
        this.trainingDAO = trainingDAO;
        this.trainerDAO = trainerDAO;
        this.traineeDAO = traineeDAO;
    }

    public Optional<Pair<Long>> createTraining(TrainingDTO trainingDTO){
        log.info("Creating training with name = {} ", trainingDTO.trainingName());

        Long trainerId = trainingDTO.trainerId();
        Long traineeId = trainingDTO.traineeId();

        if(trainerDAO.getTrainer(trainerId).isEmpty()){
            log.info("There is no Trainer with id = {} ", trainerId);
            return Optional.empty();
        }
        if(traineeDAO.getTrainee(traineeId).isEmpty()){
            log.info("There is no Trainee with id = {} ", traineeId);
            return Optional.empty();
        }

        Training newTraining = new Training();
        newTraining.setTraineeId(traineeId);
        newTraining.setTrainerId(trainerId);
        newTraining.setTrainingName(trainingDTO.trainingName());

        Optional.ofNullable(trainingDTO.trainingType())
                .ifPresent(newTraining::setTrainingType);

        newTraining.setTrainingDate(trainingDTO.trainingDate());
        newTraining.setTrainingDuration(trainingDTO.trainingDuration());

        traineeDAO.setTraining(traineeId, newTraining);
        trainerDAO.setTraining(trainerId, newTraining);
        log.info("Created training with name = {} ", trainingDTO.trainingName());

        trainingDAO.addTraining(newTraining);
        log.debug("Training added to storage with trainerId = {} and traineeId = {}", trainingDTO.trainerId(), trainingDTO.traineeId());

        return Optional.of(new Pair<>(trainerId, traineeId));
    }

    public Optional<Training> getTraining(long trainerId, long traineeId) {
        log.info("Selecting training with trainerId = {} and traineeId = {}", trainerId, traineeId);
        Pair<Long> id = new Pair<>(trainerId, traineeId);
        return trainingDAO.getTraining(id);
    }
}
