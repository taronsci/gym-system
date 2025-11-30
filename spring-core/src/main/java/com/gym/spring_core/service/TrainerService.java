package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.mapper.Mapper;
import com.gym.spring_core.model.Trainer;
import jakarta.validation.Valid;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Validated
@Service
public class TrainerService {

    private TrainerRepository trainerRepository;
    private TraineeRepository traineeRepository;
    private TrainingTypeRepository trainingTypeRepository;
    private NumberGenerator numberGenerator;
    private UsernameGenerator usernameGenerator;

    private TrainingService trainingService;


    @Autowired
    public TrainerService(TrainerRepository trainerRepository,
                          TraineeRepository traineeRepository,
                          TrainingService trainingService,
                          TrainingTypeRepository trainingTypeRepository) {
        this.trainerRepository = trainerRepository;
        this.trainingService = trainingService;
        this.trainingTypeRepository = trainingTypeRepository;
        this.traineeRepository = traineeRepository;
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
    public Trainer createTrainer(@Valid TrainerData trainerData) {
        String firstName = trainerData.userData().firstName();
        String lastName = trainerData.userData().lastName();
        log.info("Creating trainer: {} {}", firstName, lastName);

        Trainer newTrainer = new Trainer();

        newTrainer.setFirstName(firstName);
        newTrainer.setLastName(lastName);
        newTrainer.setTrainingType(getTrainingType(trainerData.specialization()));
        newTrainer.setIsActive(true);

        newTrainer.setPassword(numberGenerator.generatePassword());

        String username = usernameGenerator.calculateUsername(null, firstName, lastName);
        newTrainer.setUsername(username);

        log.info("Creating Trainer with username {}", username);
        Trainer t = trainerRepository.save(newTrainer);
        log.info("Successfully created Trainer with id {} and username {}", t.getUserId(), username);

        return t;
    }

    @RequiresAuth
    @Transactional
    public TrainerProfileResponse updateTrainer(String username, @Valid TrainerData trainerData, AuthContext authContext) {
        log.info("Updating trainer with username: {}", username);
        Trainer tr = getByUsername(username, authContext);

        log.debug("Trainer was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(trainerData.specialization())
                .ifPresent(spec -> tr.setTrainingType(getTrainingType(spec)));
        Optional.ofNullable(trainerData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(trainerData.userData().firstName())
                .ifPresent(tr::setFirstName);

        log.debug("Trainee was successfully updated with: id = {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.getIsActive());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        trainerRepository.save(tr);

        return Mapper.toTrainerProfileResponse(tr);
    }

    @Transactional(readOnly = true)
    public List<Trainer> getAll() {
        return trainerRepository.findAll();
    }

    @Transactional(readOnly = true)
    private TrainingType getTrainingType(Specialization specialization) {
        return trainingTypeRepository.findByTrainingName(specialization)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Invalid specialization %s", specialization)));
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public Trainer getTrainer(Long userId, AuthContext authContext) {
        log.info("Fetching trainer with id: {}", userId);
        return trainerRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainer with id %d not found", userId)));
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public TrainerProfileResponse getTrainerProfile(String username, AuthContext authContext) {
        log.info("Fetching Trainer profile with username: {}", username);
        Trainer tr = getByUsername(username, authContext);
        return Mapper.toTrainerProfileResponse(tr);
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public Trainer getByUsername(String username, AuthContext authContext) {
        log.info("Fetching Trainer with username: {}", username);
        return trainerRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainer with username %s not found in storage", username)));
    }

    @RequiresAuth
    @Transactional
    public Trainer changeActive(Long userId, AuthContext authContext) {
        log.info("Changing Trainer status with id = {} ", userId);
        Trainer trainer = getTrainer(userId, authContext);

        trainer.setIsActive(!trainer.getIsActive());
        trainerRepository.save(trainer);
        log.info("Successfully set active status of Trainer with id = {} ", userId);

        return trainer;
    }

    @RequiresAuth
    @Transactional
    public boolean setActive(String username, boolean isActive, AuthContext authContext) {
        log.info("Changing Trainee status with username = {}", username);
        Trainer trainer = getByUsername(username, authContext);

        if (trainer.getIsActive() == isActive)
            return false;

        trainer.setIsActive(isActive);
        trainerRepository.save(trainer);
        log.info("Successfully changed active status of Trainer with id = {} to {}", trainer.getUserId(), isActive);

        return true;
    }

    @RequiresAuth
    @Transactional
    public Trainer setPassword(String password, AuthContext authContext) {
        String username = authContext.username();
        log.info("Setting password of Trainer with username = {} ", username);
        Trainer trainer = getByUsername(username, authContext);

        trainer.setPassword(password);
        trainerRepository.save(trainer);
        log.info("Successfully set password of Trainer with username = {} ", username);

        return trainer;
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public TrainingListResponse getTrainerTrainings(TrainingListRequest trainingListRequest,
                                                    AuthContext authContext) {
        log.info("Fetching Trainings for Trainer with username = {}", trainingListRequest.username());
        getByUsername(trainingListRequest.username(), authContext);

        log.info("Calling TrainingService.getTrainerTrainingsByCriteria with criteria: {}", trainingListRequest);
        List<Training> trainingList = trainingService.getTrainerTrainingsByCriteria(trainingListRequest);
        log.info("TrainingService returned {} trainings for Trainer with username = {}", trainingList.size(), trainingListRequest.username());

        log.info("Returning TrainingListResponse for Trainer with username = {}", trainingListRequest.username());
        return Mapper.toTrainingListResponse(trainingList);
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public TrainerListResponse getAvailableTrainersForTrainee(String traineeUsername, AuthContext authContext) {
        log.info("Fetching available Trainers for Trainee with username = {} ", traineeUsername);
        Trainee trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> new EntityNotFoundException("No Trainee found with username: " + traineeUsername));

        List<Trainer> lt = trainerRepository.findTrainersNotAssignedToTrainee(trainee);

        log.info("Returning TrainerListResponse for Trainee with username = {}", traineeUsername);
        return Mapper.toTrainerListResponse(lt);
    }

    @RequiresAuth
    public boolean existsByUsername(AuthContext authContext) {
        return trainerRepository.existsByUsername(authContext.username());
    }

}
