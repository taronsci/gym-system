package com.gym.spring_core.config;

import com.gym.spring_core.dao.Pair;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class StorageInitializer {

    @Value("${data.file.path}")
    private String dataFilePath;

    @Autowired
    private Map<Long, Trainer> trainerStorage;

    @Autowired
    private Map<Long, Trainee> traineeStorage;

    @Autowired
    private Map<Pair<Long>, Training> trainingStorage;

    @Autowired
    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() throws IOException {
        log.info("Reading from file {}", dataFilePath);
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(dataFilePath)){
            if (is == null) {
                throw new FileNotFoundException("Resource not found: "+ dataFilePath);
            }

            JsonNode root = objectMapper.readTree(is);

            log.debug("Reading Trainers from {}", dataFilePath);
            List<Trainer> trainerList = objectMapper.convertValue(
                    root.get("trainers"),
                    new TypeReference<>() {
                    });
            for (Trainer t : trainerList) {
                trainerStorage.put(t.getUserId(), t);
            }

            log.debug("Reading Trainees from {}", dataFilePath);
            List<Trainee> traineeList = objectMapper.convertValue(
                    root.get("trainees"),
                    new TypeReference<>() {});
            for (Trainee tr : traineeList) {
                traineeStorage.put(tr.getUserId(), tr);
            }

            log.debug("Reading Trainings from {}", dataFilePath);
            List<Training> trainingList = objectMapper.convertValue(
                    root.get("trainings"),
                    new TypeReference<>() {});
            for (Training trn : trainingList) {
                Pair<Long> key = new Pair<>(trn.getTrainerId(), trn.getTraineeId());
                trainingStorage.put(key, trn);

                Trainer trainer = trainerStorage.values().stream()
                        .filter(t -> t.getUserId() == trn.getTrainerId())
                        .findFirst().orElse(null);
                Trainee trainee = traineeStorage.values().stream()
                        .filter(t -> t.getUserId() == trn.getTraineeId())
                        .findFirst().orElse(null);

                if (trainer != null)
                    trainer.setCurrentTraining(trn);
                if (trainee != null)
                    trainee.setCurrentTraining(trn);
            }

        }catch(IOException e){
            throw new RuntimeException("Failed to initialize storage", e);
        }
    }

}
