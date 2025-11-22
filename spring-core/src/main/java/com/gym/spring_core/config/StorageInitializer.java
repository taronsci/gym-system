package com.gym.spring_core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.spring_core.data.UserDataWrapper;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import com.gym.spring_core.service.NumberGenerator;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

@Slf4j
@Component
public class StorageInitializer {
    private String dataFilePath;

    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private TrainingRepository trainingRepository;
    private TrainingTypeRepository trainingTypeRepository;

    private ObjectMapper objectMapper;
    private NumberGenerator numberGenerator;

    public StorageInitializer(@Value("${data.file.path}") String path,
                              TraineeRepository traineeRepository,
                              TrainerRepository trainerRepository,
                              TrainingRepository trainingRepository,
                              TrainingTypeRepository trainingTypeRepository,
                              ObjectMapper objectMapper,
                              NumberGenerator numberGenerator) {
        dataFilePath = path;
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
        this.trainingRepository = trainingRepository;
        this.trainingTypeRepository = trainingTypeRepository;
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

            data.getTrainingTypes().forEach(tt ->{
                trainingTypeRepository.save(tt);
            });

            log.info("Reading Trainers from {}", dataFilePath);
            data.getTrainers().forEach(t -> {
//                long id = numberGenerator.generateId();
//                t.setUserId(id);
                trainerRepository.save(t);
            });

            log.info("Reading Trainees from {}", dataFilePath);
            data.getTrainees().forEach(t -> {
//                long id = numberGenerator.generateId();
//                t.setUserId(id);
                traineeRepository.save(t);
            });

            log.info("Reading Trainings from {}", dataFilePath);
            data.getTrainings().forEach(trn->{
//                long id = numberGenerator.generateTrainingId();
//                trn.setTrainingId(id);
                trainingRepository.save(trn);
            });

            log.info("Successfully read data from {}", dataFilePath);
        } catch (IOException e) {
            log.error("Failed to read data from {}", dataFilePath);
            throw new RuntimeException("Failed to initialize storage", e);
        }
    }
}
