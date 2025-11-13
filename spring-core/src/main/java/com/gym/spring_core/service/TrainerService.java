package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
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
    public Long createTrainer(TrainerData trainerData) {
        String firstName = trainerData.userData().firstName();
        String lastName = trainerData.userData().lastName();
        log.info("Creating trainer: {} {}", firstName, lastName);

        Trainer newTrainer = new Trainer();

        long id = numberGenerator.generateId();

        newTrainer.setUserId(id);
        newTrainer.setFirstName(firstName);
        newTrainer.setLastName(lastName);
        newTrainer.setTrainingType(getTrainingType(trainerData.specialization()));
        newTrainer.setIsActive(true);

        newTrainer.setPassword(numberGenerator.generatePassword());

        String username = usernameGenerator.calculateUsername(id, firstName, lastName);
        newTrainer.setUsername(username);

        log.info("Creating Trainer with id {} and username {}", id, username);
        trainerRepository.save(newTrainer);

        return newTrainer.getUserId();
    }

    @RequiresAuth
    @Transactional
    public Trainer updateTrainer(Long userId, TrainerData trainerData, AuthContext authContext) {
        log.info("Updating trainer with id: {}", userId);

        Trainer tr = getTrainer(userId, authContext);

        log.debug("Trainer was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(trainerData.specialization())
                .ifPresent(spec -> tr.setTrainingType(getTrainingType(spec)));
        Optional.ofNullable(trainerData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(trainerData.userData().firstName())
                .ifPresent(tr::setFirstName);

        String username = usernameGenerator.calculateUsername(userId, tr.getFirstName(), tr.getLastName());
        tr.setUsername(username);

        log.debug("Trainee was successfully updated with: id = {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.getIsActive());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        trainerRepository.save(tr);

        return tr;
    }

    @Transactional(readOnly = true)
    public List<Trainer> getAll() {
        return trainerRepository.findAll();
    }

    @Transactional(readOnly = true)
    private TrainingType getTrainingType(Specialization specialization) {
        return trainingTypeRepository.findByTrainingName(specialization)
                .orElseThrow(() -> new EntityNotFoundException("Invalid specialization: " + specialization));
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public Trainer getTrainer(Long userId, AuthContext authContext) {
        log.info("Fetching trainer with id: {}", userId);
        return trainerRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Trainer with id " + userId + " not found"));
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public Trainer getByUsername(String username, AuthContext authContext) {
        log.info("Fetching Trainer with username: {}", username);
        return trainerRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("There is no Trainer with username = " + username));
    }

    @RequiresAuth
    @Transactional
    public Trainer changeActive(Long userId, AuthContext authContext) {
        log.info("Changing Trainer status with id = {} ", userId);
        Trainer trainer = trainerRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("There is no Trainer with id = " + userId));

        trainer.setIsActive(!trainer.getIsActive());
        trainerRepository.save(trainer);
        log.info("Successfully set active status of Trainer with id = {} ", userId);

        return trainer;
    }

    @RequiresAuth
    @Transactional
    public Trainer setPassword(Long userId, String password, AuthContext authContext) {
        log.info("Setting password of Trainer with id = {} ", userId);
        Trainer trainer = trainerRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("There is no Trainer with id = " + userId));

        trainer.setPassword(password);
        trainerRepository.save(trainer);
        log.info("Successfully set password of Trainer with id = {} ", userId);

        return trainer;
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(String username,
                                              LocalDate fromDate,
                                              LocalDate toDate,
                                              String trainerName,
                                              Specialization trainingTypeName,
                                              AuthContext authContext) {
        return trainingService.getTrainerTrainingsByCriteria(username, fromDate, toDate, trainerName, trainingTypeName);
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public List<Trainer> getAvailableTrainersForTrainee(String traineeUsername, AuthContext authContext) {
        log.info("Fetching available Trainers for Trainee with username = {} ", traineeUsername);
        Trainee trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> new EntityNotFoundException("No Trainee found with username: " + traineeUsername));

        return trainerRepository.findTrainersNotAssignedToTrainee(trainee);
    }

}
