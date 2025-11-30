package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.mapper.Mapper;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Slf4j
@Validated
@Service
public class TraineeService {

    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private NumberGenerator numberGenerator;
    private UsernameGenerator usernameGenerator;

    private TrainingService trainingService;

    @Autowired
    public TraineeService(TraineeRepository traineeRepository,
                          TrainerRepository trainerRepository,
                          TrainingService trainingService) {
        this.traineeRepository = traineeRepository;
        this.trainingService = trainingService;
        this.trainerRepository = trainerRepository;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Transactional
    public Trainee createTrainee(@Valid TraineeData traineeData) {
        String firstName = traineeData.userData().firstName();
        String lastName = traineeData.userData().lastName();
        log.info("Creating trainee: {} {}", firstName, lastName);

        Trainee newTrainee = new Trainee();

        newTrainee.setFirstName(firstName);
        newTrainee.setLastName(lastName);

        newTrainee.setPassword(numberGenerator.generatePassword());
        newTrainee.setDayOfBirth(traineeData.dayOfBirth());
        newTrainee.setAddress(traineeData.address());
        newTrainee.setIsActive(true);

        String username = usernameGenerator.calculateUsername(null, firstName, lastName);
        newTrainee.setUsername(username);

        log.info("Creating Trainee with username {}", username);
        Trainee t = traineeRepository.save(newTrainee);
        log.info("Successfully created Trainee with id {} and username {}", t.getUserId(), username);

        return t;
    }

    @RequiresAuth
    @Transactional
    public TraineeProfileResponse updateTrainee(String username, @Valid TraineeData traineeData, AuthContext authContext) {
        log.info("Updating trainee with username: {}", username);
        Trainee tr = getByUsername(username, authContext);

        log.debug("Trainee was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(traineeData.address())
                .ifPresent(tr::setAddress);
        Optional.ofNullable(traineeData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(traineeData.userData().firstName())
                .ifPresent(tr::setFirstName);
        Optional.ofNullable(traineeData.dayOfBirth())
                .ifPresent(tr::setDayOfBirth);

        log.debug("Trainee was successfully updated with: id= {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.getIsActive());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        traineeRepository.save(tr);

        return Mapper.toTraineeProfileResponse(tr);
    }

    @RequiresAuth
    @Transactional
    public String deleteTraineeById(Long userId, AuthContext authContext) {
        log.info("Deleting Trainee with id: {}", userId);
        Trainee tr = getTrainee(userId, authContext);
        traineeRepository.deleteById(userId);
        log.info("Successfully deleted Trainee with id: {}", userId);
        return tr.getUsername();
    }

    @RequiresAuth
    @Transactional
    public void deleteTraineeByUsername(String username, AuthContext authContext) {
        log.info("Deleting Trainee with username: {}", username);
        int deleted = traineeRepository.deleteByUsername(username);
        if (deleted == 0)
            throw new EntityNotFoundException(String.format("Trainee with username %s not found in storage", username));
        log.info("Successfully deleted Trainee with username: {}", username);
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public String getUsername(Long userId, AuthContext authContext) {
        Trainee profile = getTrainee(userId, authContext);
        return profile.getUsername();
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public Trainee getTrainee(Long userId, AuthContext authContext) {
        log.info("Fetching Trainee with id: {}", userId);
        return traineeRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainee with id %d not found in storage", userId)));
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public TraineeProfileResponse getTraineeProfile(String username, AuthContext authContext) {
        log.info("Fetching Trainee profile with username: {}", username);
        Trainee tr = getByUsername(username, authContext);
        return Mapper.toTraineeProfileResponse(tr);
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public Trainee getByUsername(String username, AuthContext authContext) {
        log.info("Fetching Trainee with username: {}", username);
        return traineeRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainee with username %s not found in storage", username)));
    }

    @RequiresAuth
    @Transactional
    public Trainee changeActive(Long userId, AuthContext authContext) {
        log.info("Changing Trainee status with id = {}", userId);
        Trainee trainee = getTrainee(userId, authContext);

        trainee.setIsActive(!trainee.getIsActive());
        traineeRepository.save(trainee);
        log.info("Successfully changed active status of Trainee with id = {} ", userId);

        return trainee;
    }

    @RequiresAuth
    @Transactional
    public boolean setActive(String username, boolean isActive, AuthContext authContext) {
        log.info("Changing Trainee status with username = {}", username);
        Trainee trainee = getByUsername(username, authContext);

        if (trainee.getIsActive() == isActive)
            return false;

        trainee.setIsActive(isActive);
        traineeRepository.save(trainee);
        log.info("Successfully changed active status of Trainee with id = {} to {}", trainee.getUserId(), isActive);

        return true;
    }

    @RequiresAuth
    @Transactional
    public Trainee setPassword(String password, AuthContext authContext) {
        String username = authContext.username();
        log.info("Setting password of Trainee with username = {} ", username);
        Trainee trainee = getByUsername(username, authContext);

        trainee.setPassword(password);
        traineeRepository.save(trainee);
        log.info("Successfully set password of Trainee with username = {} ", username);

        return trainee;
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public TrainingListResponse getTraineeTrainings(TrainingListRequest trainingListRequest, AuthContext authContext) {
        log.info("Fetching Trainings for Trainee with username = {}", trainingListRequest.username());
        getByUsername(trainingListRequest.username(), authContext);

        log.info("Calling TrainingService.getTraineeTrainingsByCriteria with criteria: {}", trainingListRequest);
        List<Training> trainingList = trainingService.getTraineeTrainingsByCriteria(trainingListRequest);
        log.info("TrainingService returned {} trainings for Trainee with username = {}", trainingList.size(), trainingListRequest.username());

        log.info("Returning TrainingListResponse for Trainee with username = {}", trainingListRequest.username());
        return Mapper.toTrainingListResponse(trainingList);
    }

    @Transactional
    public Trainee addTrainer(Trainee trainee, String trainerUsername) {
        log.info("Adding Trainer with username {} to Trainee with username {}", trainerUsername, trainee.getUsername());
        Trainer trainer = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found with username = " + trainerUsername));

        if (!trainee.getTrainers().contains(trainer)) {
            trainee.getTrainers().add(trainer);
            trainer.getTrainees().add(trainee);
        }

        log.info("Saving Trainer {} to Trainee {}", trainerUsername, trainee.getUsername());
        return traineeRepository.save(trainee);
    }

    @RequiresAuth
    @Transactional
    public TrainerListResponse addTrainers(String traineeUsername, TrainerListRequest trainerList, AuthContext authContext) {
        log.info("Adding Trainers to Trainee with username {}", traineeUsername);
        Trainee trainee = getByUsername(traineeUsername, authContext);

        trainerList.trainerUsernameList()
                .forEach(t -> addTrainer(trainee, t));

        List<Trainer> ltr = getByUsername(traineeUsername, authContext).getTrainers();

        log.info("Returning TrainerListResponse for Trainee with username = {}", traineeUsername);
        return Mapper.toTrainerListResponse(ltr);
    }

    @RequiresAuth
    @Transactional
    public Trainee removeTrainer(Long traineeId, Long trainerId, AuthContext authContext) {
        log.info("Deleting Trainer with id={} from Trainee with id={}", trainerId, traineeId);
        Trainee trainee = getTrainee(traineeId, authContext);

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found with id = " + trainerId));

        if (trainee.getTrainers().contains(trainer)) {
            trainee.getTrainers().remove(trainer);
            trainer.getTrainees().remove(trainee);
        }

        log.info("Removing Trainer with username {} from Trainee with username {}", trainer.getUsername(), trainee.getUsername());
        return traineeRepository.save(trainee);
    }

    @RequiresAuth
    public boolean existsByUsername(AuthContext authContext) {
        return traineeRepository.existsByUsername(authContext.username());
    }
}
