package com.gym.spring_core.config;


import com.gym.spring_core.data.UserDataWrapper;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.service.NumberGenerator;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class StorageInitializer {

    private String dataFilePath;
    private Map<Long, Trainer> trainerStorage;
    private Map<Long, Trainee> traineeStorage;
    private Map<Long, Training> trainingStorage;
    private ObjectMapper objectMapper;
    private NumberGenerator numberGenerator;

    public StorageInitializer(@Value("${data.file.path}") String path,
                              Map<Long, Training> trainingStorage,
                              Map<Long, Trainee> traineeStorage,
                              Map<Long, Trainer> trainerStorage,
                              ObjectMapper objectMapper,
                              NumberGenerator numberGenerator) {
        dataFilePath = path;
        this.trainerStorage = trainerStorage;
        this.traineeStorage = traineeStorage;
        this.trainingStorage = trainingStorage;
        this.objectMapper = objectMapper;
        this.numberGenerator = numberGenerator;
    }

    @PostConstruct
    public void init() {
        log.info("Trying to read from file {}", dataFilePath);
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(dataFilePath)) {

            Optional.ofNullable(is)
                    .orElseThrow(() -> new FileNotFoundException(String.join(" ", "Resource not found:", dataFilePath)));

            UserDataWrapper data = objectMapper.readValue(is, UserDataWrapper.class);

            log.info("Reading Trainers from {}", dataFilePath);
            data.getTrainers().forEach(t -> {
                long id = numberGenerator.generateId();
                t.setUserId(id);
                trainerStorage.put(id, t);
            });

            log.info("Reading Trainees from {}", dataFilePath);
            data.getTrainees().forEach(t -> {
                long id = numberGenerator.generateId();
                t.setUserId(id);
                traineeStorage.put(id, t);
            });

            log.info("Reading Trainings from {}", dataFilePath);
            for (Training trn : data.getTrainings()) {
                long id = numberGenerator.generateTrainingId();
                trn.setTrainingId(id);

                Trainer trainer = Optional.ofNullable(trainerStorage.get(trn.getTrainerId()))
                        .orElseThrow(() -> new IllegalStateException(String.format("Trainer with id %d was not found in storage", trn.getTrainerId())));

                Trainee trainee = Optional.ofNullable(traineeStorage.get(trn.getTraineeId()))
                        .orElseThrow(() -> new IllegalStateException(String.format("Trainee with id %d was not found in storage", trn.getTraineeId())));

                trainer.setCurrentTraining(trn);
                trainee.setCurrentTraining(trn);
                trainingStorage.put(id, trn);
            }
            log.info("Successfully read data from {}", dataFilePath);
        } catch (IOException e) {
            log.error("Failed to read data from {}", dataFilePath);
            throw new RuntimeException("Failed to initialize storage", e);
        }
    }

}
