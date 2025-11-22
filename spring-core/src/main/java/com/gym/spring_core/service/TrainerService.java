package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.model.Trainer;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Slf4j
@Service
@Validated
public class TrainerService {

    private TrainerDAO trainerDAO;
    private NumberGenerator numberGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public TrainerService(TrainerDAO trainerDAO) {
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

    public Long createTrainer(@Valid TrainerData trainerData) {
        String firstName = trainerData.userData().firstName();
        String lastName = trainerData.userData().lastName();
        log.info("Creating trainer: {} {}", firstName, lastName);

        Trainer newTrainer = new Trainer();

        long id = numberGenerator.generateId();

        newTrainer.setUserId(id);
        newTrainer.setFirstName(firstName);
        newTrainer.setLastName(lastName);
        newTrainer.setSpecialization(trainerData.specialization());
        newTrainer.setActive(true);

        newTrainer.setPassword(numberGenerator.generatePassword());

        String username = usernameGenerator.calculateUsername(id, firstName, lastName);
        newTrainer.setUsername(username);

        log.info("Creating Trainer with id {} and username {}", id, username);
        trainerDAO.addTrainer(newTrainer);

        return newTrainer.getUserId();
    }

    public Trainer updateTrainer(Long userId, @Valid TrainerData trainerData) {
        log.info("Updating trainer with id: {}", userId);

        Trainer tr = getTrainer(userId)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Trainer with id %d not found", userId)));

        log.debug("Trainer was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(trainerData.specialization())
                .ifPresent(tr::setSpecialization);
        Optional.ofNullable(trainerData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(trainerData.userData().firstName())
                .ifPresent(tr::setFirstName);

        String username = usernameGenerator.calculateUsername(userId, tr.getFirstName(), tr.getLastName());
        tr.setUsername(username);

        Optional.ofNullable(trainerData.userData().isActive())
                .ifPresent(tr::setActive);
        Optional.ofNullable(trainerData.trainingType())
                .ifPresent(tr::setTrainingType);

        log.debug("Trainee was successfully updated with: id = {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.isActive());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        trainerDAO.updateTrainer(userId, tr);

        return tr;
    }

    public Optional<Trainer> getTrainer(Long userId) {
        log.info("Fetching trainer with id: {}", userId);
        return trainerDAO.getTrainer(userId);
    }
}
