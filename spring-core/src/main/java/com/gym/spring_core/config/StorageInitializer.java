package com.gym.spring_core.config;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class StorageInitializer {

    @Value("${data.file.path}")
    private String dataFilePath;

    @Autowired
    private Map<String, Trainer> trainerStorage;

    @Autowired
    private Map<String, Trainee> traineeStorage;

    @Autowired
    private Map<String, Training> trainingStorage;

    @PostConstruct
    public void init() throws IOException {
        InputStream is = getClass().getClassLoader().getResourceAsStream("data/storage-init-data.json");
        if (is == null) {
            throw new FileNotFoundException("File not found: " + dataFilePath);
        }
    }

}
