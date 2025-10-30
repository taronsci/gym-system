package com.gym.spring_core.service;

import com.gym.spring_core.dao.Pair;
import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dao.TrainingDAO;
import com.gym.spring_core.dto.TrainingDTO;
import com.gym.spring_core.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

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

        trainingDAO.addTraining(newTraining);
    }

    public Optional<Training> selectTraining(long trainerId, long traineeId) {
        Pair<Long> id = new Pair<>(trainerId, traineeId);
        return trainingDAO.getTraining(id);
    }
}
