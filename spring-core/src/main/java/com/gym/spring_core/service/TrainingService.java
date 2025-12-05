package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.data.TrainingListRequest;
import com.gym.spring_core.data.TrainingListResponse;
import com.gym.spring_core.data.TrainingTypeListResponse;
import com.gym.spring_core.mapper.TrainingMapper;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        String trainerUsername = trainingData.trainerUsername();
        String traineeUsername = trainingData.traineeUsername();

        Trainer trainer = trainerService.getByUsername(trainerUsername, authContext);
        Trainee trainee = traineeService.getByUsername(traineeUsername, authContext);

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

    @RequiresAuth
    @Transactional(readOnly = true)
    public Training getTraining(Long trainingId, AuthContext authContext) {
        log.info("Fetching training with trainingId = {}", trainingId);
        return trainingRepository.findById(trainingId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training with id %d not found", trainingId)));
    }

    @RequiresAuth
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

    @RequiresAuth
    @Transactional(readOnly = true)
    public TrainingListResponse getTraineeTrainingsByCriteria(TrainingListRequest trainingListRequest,
                                                        AuthContext authContext) {
        log.info("Fetching Trainings for Trainee with username = {}", trainingListRequest.username());
        traineeService.getByUsername(trainingListRequest.username(), authContext);
        TrainingType tt = getTrainingType(trainingListRequest.trainingType().getTrainingName());

        log.info("Finding trainee trainings with criteria: {}", trainingListRequest);
        List<Training> trainingList = trainingRepository.findTraineeTrainings(trainingListRequest.username(),
                trainingListRequest.periodFrom(),
                trainingListRequest.periodTo(),
                trainingListRequest.trainerName(),
                tt.getTrainingName());
        log.info("Returned {} trainings for Trainee with username = {}", trainingList.size(), trainingListRequest.username());

        log.info("Returning TrainingListResponse for Trainee with username = {}", trainingListRequest.username());
        return TrainingMapper.toTrainingListResponse(trainingList);
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public TrainingListResponse getTrainerTrainingsByCriteria(TrainingListRequest trainingListRequest,
                                                        AuthContext authContext) {
        log.info("Fetching Trainings for Trainer with username = {}", trainingListRequest.username());
        trainerService.getByUsername(trainingListRequest.username(), authContext);

        log.info("Finding trainer trainings with criteria: {}", trainingListRequest);
        List<Training> trainingList = trainingRepository.findTrainerTrainings(trainingListRequest.username(),
                trainingListRequest.periodFrom(),
                trainingListRequest.periodTo(),
                trainingListRequest.traineeName());
        log.info("Returned {} trainings for Trainer with username = {}", trainingList.size(), trainingListRequest.username());

        log.info("Returning TrainingListResponse for Trainer with username = {}", trainingListRequest.username());
        return TrainingMapper.toTrainingListResponse(trainingList);
    }

    @Transactional(readOnly = true)
    public int getTrainingTypeCount(){
        log.info("Fetching Training Type count");
        return (int) trainingTypeRepository.count();
    }
}
