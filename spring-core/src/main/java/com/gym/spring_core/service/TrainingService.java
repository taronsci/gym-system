package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class TrainingService {

    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private TrainingTypeRepository trainingTypeRepository;
    private TrainingRepository trainingRepository;

    private NumberGenerator numberGenerator;

    public TrainingService(TrainingRepository trainingRepository,
                           TrainingTypeRepository trainingTypeRepository,
                           TrainerRepository trainerRepository,
                           TraineeRepository traineeRepository) {
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
        this.trainingRepository = trainingRepository;
        this.trainingTypeRepository = trainingTypeRepository;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    @RequiresAuth
    @Transactional
    public Long createTraining(TrainingData trainingData, AuthContext authContext) {
        log.info("Creating training with name = {} ", trainingData.trainingName());

        Long trainerId = trainingData.trainerId();
        Long traineeId = trainingData.traineeId();

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainer with id %d not found", trainerId)));
        Trainee trainee = traineeRepository.findById(traineeId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainee with id %d not found", traineeId)));

        Training newTraining = new Training();

        long id = numberGenerator.generateId();
        newTraining.setTrainingId(id);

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

        log.info("Adding Training with id {} with trainerId = {} and traineeId = {}", id, trainerId, traineeId);
        trainingRepository.save(newTraining);

        return id;
    }

    @Transactional(readOnly = true)
    public Training getTraining(Long trainingId) {
        log.info("Fetching training with trainingId = {}", trainingId);
        return trainingRepository.findById(trainingId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training with id %d not found", trainingId)));
    }

    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainingsByCriteria(String username,
                                                        LocalDate fromDate,
                                                        LocalDate toDate,
                                                        String traineeName,
                                                        Specialization trainingTypeName) {
        return trainingRepository.findTraineeTrainings(username, fromDate, toDate, traineeName, trainingTypeName);
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainingsByCriteria(String username,
                                                        LocalDate fromDate,
                                                        LocalDate toDate,
                                                        String trainerName,
                                                        Specialization trainingTypeName) {
        return trainingRepository.findTrainerTrainings(username, fromDate, toDate, trainerName, trainingTypeName);
    }
}
