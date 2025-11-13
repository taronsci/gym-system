//package com.gym.spring_core.config;
//
//import com.gym.spring_core.model.Trainee;
//import com.gym.spring_core.model.Trainer;
//import com.gym.spring_core.model.Training;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
//
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringJUnitConfig(ApplicationConfig.class)
//public class StorageInitializerTest {
//
//    @Autowired
//    private Map<Long, Trainer> trainerStorage;
//
//    @Autowired
//    private Map<Long, Trainee> traineeStorage;
//
//    @Autowired
//    private Map<Long, Training> trainingStorage;
//
//    @Test
//    public void testStorageNotEmpty() {
//        assertFalse(trainerStorage.isEmpty(), "Trainer storage should not be empty");
//        assertFalse(traineeStorage.isEmpty(), "Trainee storage should not be empty");
//        assertFalse(trainingStorage.isEmpty(), "Training storage should not be empty");
//    }
//
//    @Test
//    public void testSpecificTrainerExists() {
//        assertTrue(trainerStorage.containsKey(1L), "Trainer David.Miller should exist");
//
//        Trainer trainer = trainerStorage.get(1L);
//        assertEquals("David.Miller", trainer.getUsername());
//    }
//
//    @Test
//    public void testSpecificTraineeExists() {
//        assertTrue(traineeStorage.containsKey(5L), "Trainee Bob.Johnson should exist");
//
//        Trainee trainee = traineeStorage.get(5L);
//        assertEquals("Bob.Johnson", trainee.getUsername());
//    }
//
//    @Test
//    public void testTrainingKeyMapping() {
//        assertTrue(trainingStorage.containsKey(1L), "Training for trainee 4 and trainer 1 should exist");
//        Training training = trainingStorage.get(1L);
//
//        assertEquals(4L, training.getTrainee().getUserId());
//        assertEquals(1L, training.getTrainer().getUserId());
//
//        assertEquals("Weightlifting Basics", training.getTrainingName());
//
////        assertEquals(1L, traineeStorage.get(4L).getCurrentTraining().getTrainingId());
////        assertEquals(1L, trainerStorage.get(1L).getCurrentTraining().getTrainingId());
//    }
//}
