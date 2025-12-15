package com.gym.spring_core.facade;

import com.gym.spring_core.auth.AuthContext;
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

    public Trainee updateTrainee(Long userId, TraineeData traineeData, AuthContext authContext) {
        return traineeService.updateTrainee(userId, traineeData, authContext);
    }

    public String deleteTrainee(Long userId, AuthContext authContext) {
        return traineeService.deleteTraineeById(userId, authContext);
    }

    public Trainee getTrainee(Long userId, AuthContext authContext) {
        return traineeService.getTrainee(userId, authContext);
    }

    //trainer
    public Long createTrainer(TrainerData trainerData) {
        return trainerService.createTrainer(trainerData);
    }

    public Trainer updateTrainer(Long userId, TrainerData trainerData, AuthContext authContext) {
        return trainerService.updateTrainer(userId, trainerData, authContext);
    }

    public Trainer getTrainer(Long userId, AuthContext authContext) {
        return trainerService.getTrainer(userId, authContext);
    }

    //training
    public Long createTraining(TrainingData trainingData, AuthContext authContext) {
        return trainingService.createTraining(trainingData, authContext);
    }

    public Training getTraining(Long trainingId, AuthContext authContext) {
        return trainingService.getTraining(trainingId, authContext);
    }
}
