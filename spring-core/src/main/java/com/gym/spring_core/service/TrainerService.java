package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dto.TrainerDTO;
import com.gym.spring_core.model.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class TrainerService {

    private TrainerDAO trainerDAO;
    private NumberGenerator numberGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public TrainerService(TrainerDAO trainerDAO){
        this.trainerDAO = trainerDAO;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    public Long createTrainer(TrainerDTO trainerDTO){
        String firstName = trainerDTO.userDTO().firstName();
        String lastName = trainerDTO.userDTO().lastName();
        log.info("Creating trainer: {} {}", firstName, lastName);

        Trainer newTrainer = new Trainer();

        long id = numberGenerator.generateId();

        newTrainer.setUserId(id);
        newTrainer.setFirstName(firstName);
        newTrainer.setLastName(lastName);
        newTrainer.setSpecialization(trainerDTO.specialization());
        newTrainer.setActive(true);

        newTrainer.setPassword(numberGenerator.generatePassword());

        String username = usernameGenerator.calculateUsername(id, firstName, lastName, () -> trainerDAO.getAllTrainers().values(), Trainer::getUserId, Trainer::getUsername);
        newTrainer.setUsername(username);
        log.info("Created trainer with username: {} ", username);

        trainerDAO.addTrainer(newTrainer);
        log.debug("Trainee added to storage with id {} and username {}", id, username);

        return newTrainer.getUserId();
    }

    public boolean updateTrainer(Long userId, TrainerDTO trainerDTO) {
        log.info("Updating trainer with id: {}", userId);

        Optional<Trainer> profile = getTrainer(userId);
        if(profile.isEmpty()) {
            log.info("Trainer with id = {} was not found in storage.", userId);
            return false;
        }

        Trainer tr = profile.get();
        log.debug("Trainer was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(trainerDTO.specialization())
                .ifPresent(tr::setSpecialization);
        Optional.ofNullable(trainerDTO.userDTO().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(trainerDTO.userDTO().firstName())
                .ifPresent(tr::setFirstName);

        String username = usernameGenerator.calculateUsername(userId, tr.getFirstName(), tr.getLastName(), () -> trainerDAO.getAllTrainers().values(), Trainer::getUserId, Trainer::getUsername);
        tr.setUsername(username);
        log.debug("Trainer username was set to: username = {}", tr.getUsername());

        Optional.ofNullable(trainerDTO.userDTO().isActive())
                .ifPresent(tr::setActive);
        Optional.ofNullable(trainerDTO.trainingType())
                .ifPresent(tr::setTrainingType);

        log.debug("Trainee was successfully updated with: id = {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.isActive());
        trainerDAO.updateTrainer(userId, tr);
        log.debug("Trainee successfully updated in storage with id {} and username {}", tr.getUserId(), tr.getUsername());

        return true;
    }

    public Optional<Trainer> getTrainer(Long userId) {
        log.info("Selecting trainer with id: {}", userId);
        return trainerDAO.getTrainer(userId);
    }
}
