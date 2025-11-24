package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.model.Specialization;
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

import java.time.LocalDate;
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
    public Long createTrainee(@Valid TraineeData traineeData) {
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

        return t.getUserId();
    }

    @RequiresAuth
    @Transactional
    public Trainee updateTrainee(Long userId, @Valid TraineeData traineeData, AuthContext authContext) {
        log.info("Updating trainee with id: {}", userId);

        Trainee tr = getTrainee(userId, authContext);

        log.debug("Trainee was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(traineeData.address())
                .ifPresent(tr::setAddress);
        Optional.ofNullable(traineeData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(traineeData.userData().firstName())
                .ifPresent(tr::setFirstName);
        Optional.ofNullable(traineeData.dayOfBirth())
                .ifPresent(tr::setDayOfBirth);

        String username = usernameGenerator.calculateUsername(userId, tr.getFirstName(), tr.getLastName());
        tr.setUsername(username);

        log.debug("Trainee was successfully updated with: id= {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.getIsActive());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        traineeRepository.save(tr);

        return tr;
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
    public Trainee setPassword(Long userId, String password, AuthContext authContext) {
        log.info("Setting password of Trainee with id = {} ", userId);
        Trainee trainee = getTrainee(userId, authContext);

        trainee.setPassword(password);
        traineeRepository.save(trainee);
        log.info("Successfully set password of Trainee with id = {} ", userId);

        return trainee;
    }

    @RequiresAuth
    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(String username,
                                              LocalDate fromDate,
                                              LocalDate toDate,
                                              String traineeName,
                                              Specialization trainingTypeName,
                                              AuthContext authContext) {
        return trainingService.getTraineeTrainingsByCriteria(username, fromDate, toDate, traineeName, trainingTypeName);
    }

    @RequiresAuth
    @Transactional
    public Trainee addTrainer(Long traineeId, Long trainerId, AuthContext authContext) {
        Trainee trainee = getTrainee(traineeId, authContext);

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found with id = " + trainerId));

        if (!trainee.getTrainers().contains(trainer)) {
            trainee.getTrainers().add(trainer);
            trainer.getTrainees().add(trainee);
        }

        return traineeRepository.save(trainee);
    }

    @RequiresAuth
    @Transactional
    public Trainee removeTrainer(Long traineeId, Long trainerId, AuthContext authContext) {
        Trainee trainee = getTrainee(traineeId, authContext);

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found with id = " + trainerId));

        if (trainee.getTrainers().contains(trainer)) {
            trainee.getTrainers().remove(trainer);
            trainer.getTrainees().remove(trainee);
        }

        return traineeRepository.save(trainee);
    }
}
