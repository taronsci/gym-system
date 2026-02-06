package com.gym.gym_service.service;

import com.gym.gym_service.auth.AuthContext;
import com.gym.gym_service.data.*;
import com.gym.gym_service.exception.ResourceConflictException;
import com.gym.gym_service.mapper.TraineeMapper;
import com.gym.gym_service.mapper.TrainerMapper;
import com.gym.gym_service.auth.TrainerAuth;
import com.gym.gym_service.data.TraineeData;
import com.gym.gym_service.mapper.TrainingMapper;
import com.gym.gym_service.model.Trainee;
import com.gym.gym_service.model.Trainer;
import com.gym.gym_service.model.Training;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Validated
@Service
public class TraineeService {

    private final PasswordEncoder passwordEncoder;
    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private NumberGenerator numberGenerator;
    private UsernameGenerator usernameGenerator;
    private TrainerAnalyticsMicroserviceClient trainerAnalyticsMicroserviceClient;

    @Autowired
    public TraineeService(TraineeRepository traineeRepository,
                          TrainerRepository trainerRepository,
                          PasswordEncoder passwordEncoder,
                          TrainerAnalyticsMicroserviceClient trainerAnalyticsMicroserviceClient) {
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
        this.passwordEncoder = passwordEncoder;
        this.trainerAnalyticsMicroserviceClient = trainerAnalyticsMicroserviceClient;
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
    public AuthContext createTrainee(@Valid TraineeData traineeData) {
        String firstName = traineeData.userData().firstName();
        String lastName = traineeData.userData().lastName();
        log.info("Creating trainee: {} {}", firstName, lastName);

        Trainee newTrainee = new Trainee();

        newTrainee.setFirstName(firstName);
        newTrainee.setLastName(lastName);

        String unencryptedPass = numberGenerator.generatePassword();
        newTrainee.setPassword(passwordEncoder.encode(unencryptedPass));
        newTrainee.setDateOfBirth(traineeData.dateOfBirth());
        newTrainee.setAddress(traineeData.address());
        newTrainee.setIsActive(true);

        String username = usernameGenerator.calculateUsername(firstName, lastName);
        newTrainee.setUsername(username);

        log.info("Creating Trainee with username {}", username);
        Trainee t = traineeRepository.save(newTrainee);
        log.info("Successfully created Trainee with id {} and username {}", t.getUserId(), username);

        return new AuthContext(username, unencryptedPass);
    }

    @Transactional
    public TraineeProfileResponse updateTrainee(String username, @Valid TraineeData traineeData) {
        log.info("Updating trainee with username: {}", username);
        Trainee tr = getByUsername(username);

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

    @Transactional
    public String deleteTraineeById(Long userId) {
        log.info("Deleting Trainee with id: {}", userId);
        Trainee trainee = getTrainee(userId);

        trainee.getTrainers().forEach(trainer -> trainer.getTrainees().remove(trainee));
        trainee.getTrainers().clear();

        LocalDateTime now = LocalDateTime.now();
        List<Training> futureTrainings = trainee.getCurrentTrainings().stream()
                .filter(t -> t.getTrainingDate().isAfter(now))
                .toList();
        log.info("Deleting Trainee={} future Trainings {}", trainee.getUsername(), futureTrainings);
        futureTrainings.forEach(t ->
                trainerAnalyticsMicroserviceClient.deleteTrainerHours(TrainingMapper.toTrainerHoursDeleteRequest(t))
        );

        traineeRepository.deleteById(userId);
        log.info("Successfully deleted Trainee with id: {}", userId);
        return trainee.getUsername();
    }

    @Transactional
    public void deleteTraineeByUsername(String username) {
        log.info("Deleting Trainee with username: {}", username);
        Trainee trainee = getByUsername(username);
        trainee.getTrainers().forEach(trainer -> trainer.getTrainees().remove(trainee));
        trainee.getTrainers().clear();

        LocalDateTime now = LocalDateTime.now();
        List<Training> futureTrainings = trainee.getCurrentTrainings().stream()
                .filter(t -> t.getTrainingDate().isAfter(now))
                .toList();
        log.info("Deleting Trainee {} future Trainings {}", username, futureTrainings);
        futureTrainings.forEach(t ->
                trainerAnalyticsMicroserviceClient.deleteTrainerHours(TrainingMapper.toTrainerHoursDeleteRequest(t))
        );

        int deleted = traineeRepository.deleteByUsername(username);
        if (deleted == 0) {
            throw new EntityNotFoundException(String.format("Trainee with username %s not found in storage", username));
        }
        log.info("Successfully deleted Trainee with username: {}", username);
    }

    @Transactional(readOnly = true)
    public String getUsername(Long userId) {
        Trainee profile = getTrainee(userId);
        return profile.getUsername();
    }

    @Transactional(readOnly = true)
    public Trainee getTrainee(Long userId) {
        log.info("Fetching Trainee with id: {}", userId);
        return traineeRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainee with id %d not found in storage", userId)));
    }

    @Transactional(readOnly = true)
    public TraineeProfileResponse getTraineeProfile(String username) {
        log.info("Fetching Trainee profile with username: {}", username);
        Trainee tr = getByUsername(username);
        return TraineeMapper.toTraineeProfileResponse(tr);
    }

    @Transactional(readOnly = true)
    public Trainee getByUsername(String username) {
        log.info("Fetching Trainee with username: {}", username);
        return traineeRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainee with username %s not found in storage", username)));
    }

    @Transactional
    public Trainee changeActive(Long userId) {
        log.info("Changing Trainee status with id = {}", userId);
        Trainee trainee = getTrainee(userId);

        trainee.setIsActive(!trainee.getIsActive());
        traineeRepository.save(trainee);
        log.info("Successfully changed active status of Trainee with id = {} ", userId);

        return trainee;
    }

    @Transactional
    public void setActive(String username, boolean isActive) {
        log.info("Changing Trainee status with username = {}", username);
        Trainee trainee = getByUsername(username);

        if (trainee.getIsActive() == isActive) {
            throw new ResourceConflictException(String.format("Trainee status is already set to %s", isActive));
        }

        trainee.setIsActive(isActive);
        traineeRepository.save(trainee);
        log.info("Successfully changed active status of Trainee with id = {} to {}", trainee.getUserId(), isActive);
    }

    @Transactional
    public Trainee setPassword(String password, AuthContext authContext) {
        String username = authContext.username();
        log.info("Setting password of Trainee with username = {} ", username);
        Trainee trainee = getByUsername(username);

        trainee.setPassword(password);
        traineeRepository.save(trainee);
        log.info("Successfully set password of Trainee with username = {} ", username);

        return trainee;
    }

    @TrainerAuth
    @Transactional
    public TrainerListResponse updateTrainers(TrainerListRequest trainerList, String traineeUsername) {
        log.info("Adding Trainers {} to Trainee with username {}", trainerList.trainerUsernameList(), traineeUsername);
        Trainee trainee = getByUsername(traineeUsername);

        List<Trainer> trainers = trainerList.trainerUsernameList().stream()
                .map(t -> trainerRepository.findByUsername(t).get())
                .toList();
        trainee.setTrainers(trainers);

        log.info("Returning TrainerListResponse for Trainee with username = {}", traineeUsername);
        return TrainerMapper.toTrainerListResponse(trainers);
    }

    public boolean existsByUsername(String username) {
        return traineeRepository.existsByUsername(username);
    }
}
