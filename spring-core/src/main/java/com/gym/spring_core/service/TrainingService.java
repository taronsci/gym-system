package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Valid
@Service
public class TrainingService {

    private TraineeService traineeService;
    private TrainerService trainerService;
    private TrainingTypeRepository trainingTypeRepository;
    private TrainingRepository trainingRepository;

    private NumberGenerator numberGenerator;

    public TrainingService(TrainingRepository trainingRepository,
                           TrainingTypeRepository trainingTypeRepository,
                           TrainerService trainerService,
                           TraineeService traineeService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingRepository = trainingRepository;
        this.trainingTypeRepository = trainingTypeRepository;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    @RequiresAuth
    @Transactional
    public Long createTraining(@Valid TrainingData trainingData, AuthContext authContext) {
        log.info("Creating training with name = {} ", trainingData.trainingName());

        Long trainerId = trainingData.trainerId();
        Long traineeId = trainingData.traineeId();

        Trainer trainer = trainerService.getTrainer(trainerId, authContext);
        Trainee trainee = traineeService.getTrainee(traineeId, authContext);

        Training newTraining = new Training();

        newTraining.setTrainee(trainee);
        newTraining.setTrainer(trainer);
        newTraining.setTrainingName(trainingData.trainingName());

        TrainingType tp = trainingTypeRepository.findById(trainingData.trainingTypeId())
                .orElseThrow(() -> new IllegalArgumentException(String.format("Training type with id = %d doesn't exist", trainingData.trainingTypeId())));
        newTraining.setTrainingType(tp);

        newTraining.setTrainingDate(trainingData.trainingDate());
        newTraining.setTrainingDuration(trainingData.trainingDuration());

        trainee.getCurrentTrainings().add(newTraining);
        trainer.getCurrentTrainings().add(newTraining);

        log.info("Adding Training with trainerId = {} and traineeId = {}", trainerId, traineeId);
        Training t = trainingRepository.save(newTraining);

        return t.getTrainingId();
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public Training getTraining(Long trainingId, AuthContext authContext) {
        log.info("Fetching training with trainingId = {}", trainingId);
        return trainingRepository.findById(trainingId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training with id %d not found", trainingId)));
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainingsByCriteria(String username,
                                                        LocalDate fromDate,
                                                        LocalDate toDate,
                                                        String trainerName,
                                                        Specialization trainingTypeName,
                                                        AuthContext authContext) {
        traineeService.getByUsername(username, authContext);
        trainerService.getByUsername(trainerName, authContext);
        return trainingRepository.findTraineeTrainings(username, fromDate, toDate, trainerName, trainingTypeName);
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainingsByCriteria(String username,
                                                        LocalDate fromDate,
                                                        LocalDate toDate,
                                                        String traineeName,
                                                        Specialization trainingTypeName,
                                                        AuthContext authContext) {
        traineeService.getByUsername(traineeName, authContext);
        trainerService.getByUsername(username, authContext);
        return trainingRepository.findTrainerTrainings(username, fromDate, toDate, traineeName, trainingTypeName);
    }
}
