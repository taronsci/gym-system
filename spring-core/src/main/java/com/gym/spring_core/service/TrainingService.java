package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainingDAO;
import com.gym.spring_core.dto.TrainingDTO;
import com.gym.spring_core.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TrainingService {
    private TrainingDAO trainingDAO;


    @Autowired
    public TrainingService(TrainingDAO trainingDAO){
        this.trainingDAO = trainingDAO;
    }

    public void createTraining(TrainingDTO trainingDTO){
        Training newTraining = new Training();
        newTraining.setTraineeId(trainingDTO.traineeId());
        newTraining.setTrainerId(trainingDTO.trainerId());
        newTraining.setTrainingName(trainingDTO.trainingName());
        newTraining.setTrainingType(trainingDTO.trainingType());
        newTraining.setTrainingDate(trainingDTO.trainingDate());
        newTraining.setTrainingDuration(trainingDTO.trainingDuration());

        trainingDAO.addTraining(newTraining);
    }

    public Optional<Training> selectTrainer() {
//        return trainingDAO.getTraining();
        return Optional.empty();
    }
}
