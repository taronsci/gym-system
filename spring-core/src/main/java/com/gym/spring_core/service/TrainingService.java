package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.data.TrainingListRequest;
import com.gym.spring_core.data.TrainingTypeListResponse;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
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
import java.util.Optional;

@Slf4j
@Valid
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
    public Long createTraining(@Valid TrainingData trainingData, AuthContext authContext) {
        log.info("Creating training with name = {} ", trainingData.trainingName());

        String trainerUsername = trainingData.trainerUsername();
        String traineeUsername = trainingData.traineeUsername();

        Trainer trainer = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainer with username %s not found", trainerUsername)));
        Trainee trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainee with username %s not found", traineeUsername)));

        Training newTraining = new Training();

        newTraining.setTrainee(trainee);
        newTraining.setTrainer(trainer);
        newTraining.setTrainingName(trainingData.trainingName());

        TrainingType tp = trainingTypeRepository.findById(trainingData.trainingTypeId())
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training type with id = %d doesn't exist", trainingData.trainingTypeId())));
        newTraining.setTrainingType(tp);

        newTraining.setTrainingDate(trainingData.trainingDate());
        newTraining.setTrainingDuration(trainingData.trainingDuration());

        trainee.getCurrentTrainings().add(newTraining);
        trainer.getCurrentTrainings().add(newTraining);

        log.info("Adding Training with trainerId = {} and traineeId = {}", trainer.getUserId(), trainee.getUserId());
        Training t = trainingRepository.save(newTraining);

        return t.getTrainingId();
    }

    @Transactional(readOnly = true)
    public Training getTraining(Long trainingId) {
        log.info("Fetching training with trainingId = {}", trainingId);
        return trainingRepository.findById(trainingId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training with id %d not found", trainingId)));
    }

    @Transactional(readOnly = true)
    public TrainingType getTrainingType(Specialization specialization) {
        return trainingTypeRepository.findByTrainingName(specialization)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training Type with name %s not found", specialization)));
    }

    @Transactional(readOnly = true)
    public TrainingTypeListResponse getAllTrainingTypes() {
        List<TrainingType> ltt = trainingTypeRepository.findAll();
        return new TrainingTypeListResponse(ltt);
    }

    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainingsByCriteria(TrainingListRequest trainingListRequest) {
        TrainingType tt = getTrainingType(trainingListRequest.trainingType().getTrainingName());

        return trainingRepository.findTraineeTrainings(trainingListRequest.username(),
                trainingListRequest.periodFrom(),
                trainingListRequest.periodTo(),
                trainingListRequest.trainerName(),
                tt.getTrainingName());
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainingsByCriteria(TrainingListRequest trainingListRequest) {
        return trainingRepository.findTrainerTrainings(trainingListRequest.username(),
                trainingListRequest.periodFrom(),
                trainingListRequest.periodTo(),
                trainingListRequest.traineeName());
    }
}
