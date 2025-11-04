package com.gym.spring_core;

import ch.qos.logback.classic.Level;
import com.gym.spring_core.config.ApplicationConfig;
import com.gym.spring_core.dao.Pair;
import com.gym.spring_core.dto.TraineeDTO;
import com.gym.spring_core.dto.TrainerDTO;
import com.gym.spring_core.dto.TrainingDTO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.facade.GymFacade;
import com.gym.spring_core.model.*;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import ch.qos.logback.classic.Logger;

public class GymApplication {
    public static void main(String[] args) {
        //disable logging to see outputs
        Logger rootLogger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.OFF);

        ApplicationContext context = new AnnotationConfigApplicationContext(ApplicationConfig.class);
        GymFacade gymFacade = context.getBean(GymFacade.class);

        Trainee presetTrainee = gymFacade.getTrainee(1L).get();
        System.out.println("A Trainee added from file is:\n" + presetTrainee);

        TraineeDTO traineeData = new TraineeDTO(
                new UserDTO(
                        null,
                        "Taron",
                        "Schisas",
                        true),
                LocalDate.of(1000,10,1),
                "ABC drive"
        );
        TrainerDTO trainerData = new TrainerDTO(
                new UserDTO(
                        null,
                        "FirstName",
                        "LastName",
                        true),
                Specialization.PHYSICAL_THERAPY,
                TrainingType.STRENGTH
        );

        Long traineeId = gymFacade.createTrainee(traineeData);
        Long trainerId = gymFacade.createTrainer(trainerData);

        TrainingDTO trainingDTO = new TrainingDTO(
                trainerId,
                traineeId,
                "Morning training",
                TrainingType.STRENGTH,
                LocalDateTime.now(),
                Duration.ofMinutes(30)
        );

        // Assume .get()s will return happy values
        Pair<Long> ids = gymFacade.createTraining(trainingDTO).get();

        Trainee trainee = gymFacade.getTrainee(traineeId).get();
        System.out.println("Trainee is:\n" + trainee);

        Trainer trainer = gymFacade.getTrainer(trainerId).get();
        System.out.println("Trainer is:\n" + trainer);

        Training training = gymFacade.getTraining(ids.trainerId(),ids.traineeId()).get();
        System.out.println("Training is:\n" + training);
    }
}
