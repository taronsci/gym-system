package com.gym.spring_core.facade;

import com.gym.spring_core.dao.Pair;
import com.gym.spring_core.dto.TraineeDTO;
import com.gym.spring_core.dto.TrainerDTO;
import com.gym.spring_core.dto.TrainingDTO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.service.TraineeService;
import com.gym.spring_core.service.TrainerService;
import com.gym.spring_core.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GymFacade {
    private final TrainingService trainingService;
    private final TraineeService traineeService;
    private final TrainerService trainerService;

    @Autowired
    public GymFacade(TrainingService trainingService, TraineeService traineeService, TrainerService trainerService){
        this.traineeService = traineeService;
        this.trainingService = trainingService;
        this.trainerService = trainerService;
    }

    //trainee
    public Long createTrainee(TraineeDTO traineeDTO) {
        return traineeService.createTrainee(traineeDTO);
    }

    public boolean updateTrainee(Long userId, TraineeDTO traineeDTO) {
        return traineeService.updateTrainee(userId, traineeDTO);
    }

    public Optional<String> deleteTrainee(Long userId) {
        return traineeService.deleteTrainee(userId);
    }

    public Optional<Trainee> getTrainee(Long userId) {
        return traineeService.getTrainee(userId);
    }

    //trainer
    public Long createTrainer(TrainerDTO trainerDTO) {
        return trainerService.createTrainer(trainerDTO);
    }

    public boolean updateTrainer(Long userId, TrainerDTO trainerDTO) {
        return trainerService.updateTrainer(userId, trainerDTO);
    }

    public Optional<Trainer> getTrainer(Long userId) {
        return trainerService.getTrainer(userId);
    }

    //training
    public Optional<Pair<Long>> createTraining(TrainingDTO trainingDTO) {
        return trainingService.createTraining(trainingDTO);
    }

    public Optional<Training> getTraining(long trainerId, long traineeId) {
        return trainingService.getTraining(trainerId, traineeId);
    }
}
