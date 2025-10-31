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

    public void createTraining(TrainingDTO trainingDTO){
        log.info("Creating training with name = {} ", trainingDTO.trainingName());

        Training newTraining = new Training();
        newTraining.setTraineeId(trainingDTO.traineeId());
        newTraining.setTrainerId(trainingDTO.trainerId());
        newTraining.setTrainingName(trainingDTO.trainingName());

        if(trainingDTO.trainingType() != null)
            newTraining.setTrainingType(trainingDTO.trainingType());

        newTraining.setTrainingDate(trainingDTO.trainingDate());
        newTraining.setTrainingDuration(trainingDTO.trainingDuration());

        traineeDAO.setTraining(trainingDTO.traineeId(), newTraining);
        trainerDAO.setTraining(trainingDTO.trainerId(), newTraining);
        log.info("Created training with name = {} ", trainingDTO.trainingName());

        trainingDAO.addTraining(newTraining);
        log.debug("Training added to storage with trainerId = {} and traineeId = {}", trainingDTO.trainerId(), trainingDTO.traineeId());

    }

    public Optional<Training> selectTraining(long trainerId, long traineeId) {
        log.info("Selecting training with trainerId = {} and traineeId = {}", trainerId, traineeId);
        Pair<Long> id = new Pair<>(trainerId, traineeId);
        return trainingDAO.getTraining(id);
    }
}
