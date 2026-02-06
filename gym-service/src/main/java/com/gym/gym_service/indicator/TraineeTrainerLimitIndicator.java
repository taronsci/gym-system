package com.gym.gym_service.indicator;

import com.gym.gym_service.service.TraineeService;
import com.gym.gym_service.service.TrainerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;


@Component
public class TraineeTrainerLimitIndicator implements HealthIndicator {

    private TrainerService trainerService;
    private TraineeService traineeService;
    private int allowedMaxTrainerCount;

    public TraineeTrainerLimitIndicator(@Value("${trainer.allowed.max-count}") int allowedMaxTrainerCount,
                                        TrainerService trainerService,
                                        TraineeService traineeService) {
        this.allowedMaxTrainerCount = allowedMaxTrainerCount;
        this.trainerService = trainerService;
        this.traineeService = traineeService;
    }

    public Health health() {
        int maxCount = traineeService.getAll().stream()
                .mapToInt(t -> trainerService.getTraineeTrainerCount(t.getUsername()))
                .max()
                .orElse(0);

        if (maxCount > allowedMaxTrainerCount) {
            return Health.down()
                    .withDetail("error", "Too many trainers assigned to a single trainee")
                    .withDetail("trainer count max", maxCount)
                    .withDetail("allowed max", allowedMaxTrainerCount)
                    .build();
        }

        return Health.up().build();
    }
}
