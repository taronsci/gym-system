package com.gym.spring_core.service;

import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.auth.TraineeAuth;
import com.gym.spring_core.auth.TrainerAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.repository.TrainingDAO;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Valid
@Service
public class TrainingService {

    private TraineeService traineeService;
    private TrainerService trainerService;
    private TrainingTypeRepository trainingTypeRepository;
    private TrainingRepository trainingRepository;
    private TrainingDAO trainingDAO;
    private TrainerMicroserviceClient trainerMicroserviceClient;

    private NumberGenerator numberGenerator;

    public TrainingService(TrainingRepository trainingRepository,
                           TrainingTypeRepository trainingTypeRepository,
                           TrainingDAO trainingDAO,
                           TrainerService trainerService,
                           TraineeService traineeService,
                           TrainerMicroserviceClient trainerMicroserviceClient) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingRepository = trainingRepository;
        this.trainingTypeRepository = trainingTypeRepository;
        this.trainingDAO = trainingDAO;
        this.trainerMicroserviceClient = trainerMicroserviceClient;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    @Transactional
    public Long createTraining(@Valid TrainingData trainingData) {
        log.info("Creating training with name = {} ", trainingData.trainingName());

        String trainerUsername = trainingData.trainerUsername();
        String traineeUsername = trainingData.traineeUsername();

        Trainer trainer = trainerService.getByUsername(trainerUsername);
        Trainee trainee = traineeService.getByUsername(traineeUsername);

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

        trainerMicroserviceClient.addTrainerHours(TrainingMapper.toTrainerHoursRequest(t));

        return t.getTrainingId();
    }

    @Transactional
    public void deleteTraining(String traineeUsername, String trainerUsername, LocalDateTime date) {
        log.info("Deleting Training with trainee {} trainer {} date {}", traineeUsername, trainerUsername, date);
        Trainer trainer = trainerService.getByUsername(trainerUsername);
        Trainee trainee = traineeService.getByUsername(traineeUsername);

        Training training = trainingRepository
                .findByTraineeAndTrainerAndTrainingDate(trainee, trainer, date)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Training with trainee %s trainer %s date %s not found",
                                traineeUsername, trainerUsername, date)
                ));

        trainer.getCurrentTrainings().remove(training);
        trainee.getCurrentTrainings().remove(training);

        trainerMicroserviceClient.deleteTrainerHours(TrainingMapper.toTrainerHoursRequest(training));

        trainingRepository.delete(training);
        log.info("Successfully deleted Training with trainee {} trainer {} date {}", traineeUsername, trainerUsername, date);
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
    public List<TrainingType> getAllTrainingTypes() {
        log.info("Fetching all training types");
        return trainingTypeRepository.findAll();
    }

    @TraineeAuth
    @Transactional(readOnly = true)
    public List<TraineeTrainingResponse> getTraineeTrainingsByCriteria(TrainingsCriteria trainingsCriteria) {
        log.info("Fetching Trainings for Trainee with username = {}", trainingsCriteria.username());
        Optional<TrainingType> tt = Optional.ofNullable(trainingsCriteria.trainingTypeName())
                .map(this::getTrainingType);

        log.info("Finding trainee trainings with criteria: {}", trainingsCriteria);
        List<Training> trainingList = trainingDAO.findTraineeTrainings(
                trainingsCriteria.username(),
                trainingsCriteria.periodFrom(),
                trainingsCriteria.periodTo(),
                trainingsCriteria.trainerName(),
                tt.map(TrainingType::getTrainingName).orElse(null));
        log.info("Returned {} trainings for Trainee with username = {}", trainingList.size(), trainingsCriteria.username());

        log.info("Returning TrainingListResponse for Trainee with username = {}", trainingsCriteria.username());
        return TrainingMapper.toTraineeTrainingResponseList(trainingList);
    }

    @TrainerAuth
    @Transactional(readOnly = true)
    public List<TrainerTrainingResponse> getTrainerTrainingsByCriteria(TrainingsCriteria trainingsCriteria) {
        log.info("Fetching Trainings for Trainer with username = {}", trainingsCriteria.username());

        log.info("Finding trainer trainings with criteria: {}", trainingsCriteria);
        List<Training> trainingList = trainingDAO.findTrainerTrainings(
                trainingsCriteria.username(),
                trainingsCriteria.periodFrom(),
                trainingsCriteria.periodTo(),
                trainingsCriteria.traineeName());
        log.info("Returned {} trainings for Trainer with username = {}", trainingList.size(), trainingsCriteria.username());

        log.info("Returning TrainingListResponse for Trainer with username = {}", trainingsCriteria.username());
        return TrainingMapper.toTrainerTrainingResponseList(trainingList);
    }

    @Transactional(readOnly = true)
    public int getTrainingTypeCount() {
        log.info("Fetching Training Type count");
        return (int) trainingTypeRepository.count();
    }

    @Transactional(readOnly = true)
    public int getTrainingsAfterCount(LocalDateTime dateTime) {
        log.info("Fetching Trainings count after {}", dateTime);
        return trainingRepository.countByTrainingDateAfter(dateTime);
    }

    @TrainerAuth
    public List<TrainingMonthlyDurationResponse> getTrainerTrainingHoursSummary(String trainerUsername){
        return trainerMicroserviceClient.getTrainerHours(trainerUsername);
    }
}
