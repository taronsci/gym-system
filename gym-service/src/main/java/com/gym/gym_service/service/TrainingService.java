package com.gym.gym_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.auth.TraineeAuth;
import com.gym.gym_service.auth.TrainerAuth;
import com.gym.gym_service.data.*;
import com.gym.gym_service.messaging.TrainerAnalyticsSender;
import com.gym.gym_service.repository.TrainingDAO;
import com.gym.gym_service.mapper.TrainingMapper;
import com.gym.gym_service.model.*;
import com.gym.gym_service.repository.TrainingRepository;
import com.gym.gym_service.repository.TrainingTypeRepository;
import jakarta.jms.JMSException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Valid
@Service
public class TrainingService {

    private TraineeService traineeService;
    private TrainerService trainerService;
    private TrainingTypeRepository trainingTypeRepository;
    private TrainingRepository trainingRepository;
    private TrainingDAO trainingDAO;
    private TrainerAnalyticsSender trainerAnalyticsSender;

    private NumberGenerator numberGenerator;

    public TrainingService(TrainingRepository trainingRepository,
                           TrainingTypeRepository trainingTypeRepository,
                           TrainingDAO trainingDAO,
                           TrainerService trainerService,
                           TraineeService traineeService,
                           TrainerAnalyticsSender trainerAnalyticsSender) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingRepository = trainingRepository;
        this.trainingTypeRepository = trainingTypeRepository;
        this.trainingDAO = trainingDAO;
        this.trainerAnalyticsSender = trainerAnalyticsSender;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    @Transactional
    public Training createTraining(@Valid TrainingData trainingData) {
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

        return trainingRepository.save(newTraining);
    }

    @Transactional
    public void deleteTraining(UUID uuid) {
        log.info("Deleting Training with uuid {}", uuid);
        Training training = trainingRepository
                .findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training with uuid %s", uuid)));

        Trainer trainer = training.getTrainer();
        Trainee trainee = training.getTrainee();

        trainer.getCurrentTrainings().remove(training);
        trainee.getCurrentTrainings().remove(training);

        trainingRepository.delete(training);
        log.info("Successfully deleted Training with uuid {}. trainee={} trainer={} date={}", uuid, trainee.getUsername(), trainer.getUsername(), training.getTrainingDate());
    }

    @Transactional(readOnly = true)
    public Training getTraining(Long trainingId) {
        log.info("Fetching training with trainingId = {}", trainingId);
        return trainingRepository.findById(trainingId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training with id %d not found", trainingId)));
    }

    @Transactional(readOnly = true)
    public Training getTraining(UUID uuid) {
        log.info("Fetching training with training uuid = {}", uuid);
        return trainingRepository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Training with uuid %s not found", uuid)));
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

    @Transactional
    public void setTrainingStatus(Training training, TrainingStatus trainingStatus) {
        log.info("Setting Training status of training with uuid {} to {}", training.getUuid(), trainingStatus);
        training.setStatus(trainingStatus);
        trainingRepository.save(training);
    }

    @TrainerAuth
    public List<TrainingMonthlyDurationResponse> getTrainerTrainingHoursSummary(String trainerUsername) throws JMSException, JsonProcessingException {
        log.info("Fetching Trainer analytics for {}", trainerUsername);
        return trainerAnalyticsSender.sendTrainerHoursQuery(new TrainerHoursRequest(trainerUsername));
    }
}
