package com.gym.spring_core.facade;

import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.data.TrainingData;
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
    public GymFacade(TrainingService trainingService, TraineeService traineeService, TrainerService trainerService) {
        this.traineeService = traineeService;
        this.trainingService = trainingService;
        this.trainerService = trainerService;
    }

    //trainee
    public Long createTrainee(TraineeData traineeData) {
        return traineeService.createTrainee(traineeData);
    }

    public Trainee updateTrainee(Long userId, TraineeData traineeData) {
        return traineeService.updateTrainee(userId, traineeData);
    }

    public Optional<String> deleteTrainee(Long userId) {
        return traineeService.deleteTrainee(userId);
    }

    public Optional<Trainee> getTrainee(Long userId) {
        return traineeService.getTrainee(userId);
    }

    //trainer
    public Long createTrainer(TrainerData trainerData) {
        return trainerService.createTrainer(trainerData);
    }

    public Trainer updateTrainer(Long userId, TrainerData trainerData) {
        return trainerService.updateTrainer(userId, trainerData);
    }

    public Optional<Trainer> getTrainer(Long userId) {
        return trainerService.getTrainer(userId);
    }

    //training
    public Optional<Long> createTraining(TrainingData trainingData) {
        return trainingService.createTraining(trainingData);
    }

    public Optional<Training> getTraining(Long trainingId) {
        return trainingService.getTraining(trainingId);
    }
}
