package com.gym.spring_core.dao;

import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class TraineeDAO {

    private Map<Long, Trainee> traineeStorage;

    @Autowired
    public void setTraineeStorage(Map<Long, Trainee> storage) {
        this.traineeStorage = storage;
    }

    public void addTrainee(Trainee user) {
        log.info("Storing Trainee with id: {} username: {}", user.getUserId(), user.getUsername());
        traineeStorage.put(user.getUserId(), user);
        log.info("Stored Trainee with id: {}", user.getUserId());
    }

    public Trainee removeTrainee(Long userId) {
        if (Optional.ofNullable(traineeStorage.get(userId)).isEmpty())
            throw new IllegalArgumentException(String.format("Trainee with id %d doesn't exist", userId));
        log.info("Removing Trainee from storage with id: {}", userId);
        Trainee tr = traineeStorage.remove(userId);
        log.info("Removed Trainee from storage with id: {} username: {}", userId, tr.getUsername());
        return tr;
    }

    public void updateTrainee(Long userId, String username, TraineeData traineeData) {
        Trainee tr = getTrainee(userId)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Trainee with id %d not found in storage", userId)));
        log.info("Updating Trainee with id: {}", userId);

        Optional.ofNullable(traineeData.address())
                .ifPresent(tr::setAddress);
        Optional.ofNullable(traineeData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(traineeData.userData().firstName())
                .ifPresent(tr::setFirstName);
        Optional.ofNullable(traineeData.userData().isActive())
                .ifPresent(tr::setActive);

        tr.setUsername(username);

        log.info("Updated Trainee with id: {}", userId);
    }

    public Optional<Trainee> getTrainee(Long userId) {
        log.info("Fetching Trainee from storage with id: {}", userId);
        Optional<Trainee> tr = Optional.ofNullable(traineeStorage.get(userId));
        log.info("Fetched Trainee from storage with id: {}", userId);
        return tr;
    }

    public Map<Long, Trainee> getAllTrainees() {
        log.info("Fetching all Trainees from storage");
        Map<Long, Trainee> mp = Collections.unmodifiableMap(traineeStorage);
        log.info("Fetched all Trainees from storage");
        return mp;
    }
}
