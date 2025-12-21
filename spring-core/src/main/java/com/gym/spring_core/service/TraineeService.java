package com.gym.spring_core.service;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.exception.ResourceConflictException;
import com.gym.spring_core.mapper.TraineeMapper;
import com.gym.spring_core.mapper.TrainerMapper;
import com.gym.spring_core.auth.TrainerAuth;
import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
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

    @Autowired
    public TraineeService(TraineeRepository traineeRepository, TrainerRepository trainerRepository) {
        this.traineeRepository = traineeRepository;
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
        newTrainee.setDateOfBirth(traineeData.dateOfBirth());
        newTrainee.setAddress(traineeData.address());
        newTrainee.setIsActive(true);

        String username = usernameGenerator.calculateUsername(firstName, lastName);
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
        Optional.ofNullable(traineeData.dateOfBirth())
                .ifPresent(tr::setDateOfBirth);

        log.debug("Trainee was successfully updated with: id= {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.getIsActive());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        traineeRepository.save(tr);

        return TraineeMapper.toTraineeProfileResponse(tr);
    }

    @Transactional(readOnly = true)
    public List<Trainee> getAll() {
        return traineeRepository.findAll();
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
        Trainee trainee = getByUsername(username, authContext);
        trainee.getTrainers().forEach(trainer -> trainer.getTrainees().remove(trainee));
        trainee.getTrainers().clear();
        int deleted = traineeRepository.deleteByUsername(username);
        if (deleted == 0) {
            throw new EntityNotFoundException(String.format("Trainee with username %s not found in storage", username));
        }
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
        return TraineeMapper.toTraineeProfileResponse(tr);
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
    public void setActive(String username, boolean isActive, AuthContext authContext) {
        log.info("Changing Trainee status with username = {}", username);
        Trainee trainee = getByUsername(username, authContext);

        if (trainee.getIsActive() == isActive) {
            throw new ResourceConflictException(String.format("Trainee status is already set to %s", isActive));
        }

        trainee.setIsActive(isActive);
        traineeRepository.save(trainee);
        log.info("Successfully changed active status of Trainee with id = {} to {}", trainee.getUserId(), isActive);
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

    @TrainerAuth
    @RequiresAuth
    @Transactional
    public TrainerListResponse updateTrainers(TrainerListRequest trainerList, String traineeUsername, AuthContext authContext) {
        log.info("Adding Trainers {} to Trainee with username {}", trainerList.trainerUsernameList(), traineeUsername);
        Trainee trainee = getByUsername(traineeUsername, authContext);

        List<Trainer> trainers = trainerList.trainerUsernameList().stream()
                .map(t -> trainerRepository.findByUsername(t).get())
                .toList();
        trainee.setTrainers(trainers);

        log.info("Returning TrainerListResponse for Trainee with username = {}", traineeUsername);
        return TrainerMapper.toTrainerListResponse(trainers);
    }

    @RequiresAuth
    public boolean existsByUsername(AuthContext authContext) {
        return traineeRepository.existsByUsername(authContext.username());
    }
}
