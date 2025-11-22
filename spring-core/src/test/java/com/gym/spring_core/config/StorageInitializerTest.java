package com.gym.spring_core.config;

import com.gym.spring_core.model.*;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import com.gym.spring_core.repository.TrainingRepository;
import com.gym.spring_core.repository.TrainingTypeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(ApplicationConfig.class)
public class StorageInitializerTest {

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Test
    void testDatabaseNotEmpty() {
        List<TrainingType> trainingTypes = trainingTypeRepository.findAll();
        assertFalse(trainingTypes.isEmpty(), "Training types should be populated");

        List<Trainer> trainers = trainerRepository.findAll();
        assertFalse(trainers.isEmpty(), "Trainers should be populated");

        List<Trainee> trainees = traineeRepository.findAll();
        assertFalse(trainees.isEmpty(), "Trainees should be populated");

        List<Training> trainings = trainingRepository.findAll();
        assertFalse(trainings.isEmpty(), "Trainings should be populated");
    }

    @Test
    public void testTrainingTypeExists() {
        assertTrue(trainingTypeRepository.existsById(1L),
                "TrainingType with ID 1 should exist");

        TrainingType type = trainingTypeRepository.findById(1L)
                .orElseThrow(() -> new AssertionError("TrainingType 1 not found"));

        assertEquals(Specialization.PHYSICAL_THERAPY, type.getTrainingName());
    }

    @Test
    public void testSpecificTrainerExists() {
        assertTrue(trainerRepository.existsById(2L),
                "Trainer with ID 2 (Eva.Wilson) should exist");

        Trainer trainer = trainerRepository.findById(2L)
                .orElseThrow(() -> new AssertionError("Trainer not found"));

        assertEquals("Eva.Wilson", trainer.getUsername(),
                "Trainer username should match expected value");
    }

    @Test
    public void testSpecificTraineeExists() {
        assertTrue(traineeRepository.existsById(5L),
                "Trainee with ID 5 (Bob.Johnson) should exist");

        Trainee trainee = traineeRepository.findById(5L)
                .orElseThrow(() -> new AssertionError("Trainee not found"));

        assertEquals("Bob.Johnson", trainee.getUsername(),
                "Trainee username should match expected value");

    }

    @Test
    public void testTrainingKeyMapping() {
        assertTrue(trainingRepository.existsById(1L),
                "Training with ID 1 should exist");

        Training training = trainingRepository.findById(1L)
                .orElseThrow(() -> new AssertionError("Training with ID 1 not found"));

        assertEquals(4L, training.getTrainee().getUserId());
        assertEquals(1L, training.getTrainer().getUserId());

        assertEquals("Weightlifting Basics", training.getTrainingName());
    }

}
