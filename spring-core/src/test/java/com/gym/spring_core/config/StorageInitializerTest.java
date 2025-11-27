package com.gym.spring_core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.spring_core.data.UserDataWrapper;
import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StorageInitializerTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private StorageInitializer storageInitializer;

    @Test
    void testDatabaseNotEmpty() {
        UserDataWrapper fakeData = getUserDataWrapper();

        try {
            when(objectMapper.readValue(any(InputStream.class), eq(UserDataWrapper.class)))
                    .thenReturn(fakeData);

            storageInitializer = new StorageInitializer(
                    "data/storage-init-data.json",
                    traineeRepository,
                    trainerRepository,
                    trainingRepository,
                    trainingTypeRepository,
                    objectMapper
            );

            storageInitializer.init();

            verify(trainingTypeRepository, times(2)).save(any(TrainingType.class));
            verify(trainerRepository, times(2)).save(any(Trainer.class));
            verify(traineeRepository, times(2)).save(any(Trainee.class));
            verify(trainingRepository, times(2)).save(any(Training.class));

        } catch (IOException e) {
            fail("make sure the file path specified in new StorageInitializer() is a valid path");
        }
    }

    private static UserDataWrapper getUserDataWrapper() {
        UserDataWrapper fakeData = new UserDataWrapper();

        TrainingType tt1 = new TrainingType();
        TrainingType tt2 = new TrainingType();
        fakeData.setTrainingTypes(List.of(tt1, tt2));

        Trainer trn1 = new Trainer();
        Trainer trn2 = new Trainer();
        fakeData.setTrainers(List.of(trn1, trn2));

        Trainee trainee1 = new Trainee();
        Trainee trainee2 = new Trainee();
        fakeData.setTrainees(List.of(trainee1, trainee2));

        Training training1 = new Training();
        Training training2 = new Training();
        fakeData.setTrainings(List.of(training1, training2));
        return fakeData;
    }
}
