package com.gym.spring_core.dao;

import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class TrainerDAO {

    private Map<Long, Trainer> trainerStorage;

    @Autowired
    public void setTrainerStorage(Map<Long, Trainer> storage) {
        this.trainerStorage = storage;
    }

    public void addTrainer(Trainer user) {
        log.info("Storing Trainer with id: {} username: {}", user.getUserId(), user.getUsername());
        trainerStorage.put(user.getUserId(), user);
        log.info("Stored Trainer with id: {}", user.getUserId());
    }

    public void updateTrainer(Long userId, String username, TrainerData trainerData) {
        Trainer tr = getTrainer(userId)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Trainer with id %d not found", userId)));
        log.info("Updating Trainer with id: {}", userId);

        Optional.ofNullable(trainerData.specialization())
                .ifPresent(tr::setSpecialization);
        Optional.ofNullable(trainerData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(trainerData.userData().firstName())
                .ifPresent(tr::setFirstName);

        Optional.ofNullable(trainerData.userData().isActive())
                .ifPresent(tr::setActive);
        Optional.ofNullable(trainerData.trainingType())
                .ifPresent(tr::setTrainingType);

        tr.setUsername(username);

        log.info("Updated Trainer with id: {}", userId);
    }

    public Optional<Trainer> getTrainer(Long userId) {
        log.info("Fetching Trainer from storage with id: {}", userId);
        Optional<Trainer> tr = Optional.ofNullable(trainerStorage.get(userId));
        log.info("Fetched Trainer from storage with id: {}", userId);
        return tr;
    }

    public Map<Long, Trainer> getAllTrainers() {
        log.info("Fetching all Trainers from storage");
        Map<Long, Trainer> mp = Collections.unmodifiableMap(trainerStorage);
        log.info("Fetched all Trainers from storage");
        return mp;
    }
}
