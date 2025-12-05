package com.gym.spring_core.indicator;

import com.gym.spring_core.service.TraineeService;
import com.gym.spring_core.service.TrainerService;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;


@Component
public class TraineeTrainerLimitIndicator implements HealthIndicator {

    private TrainerService trainerService;
    private TraineeService traineeService;

    public TraineeTrainerLimitIndicator(TrainerService trainerService,
                                        TraineeService traineeService) {
        this.trainerService = trainerService;
        this.traineeService = traineeService;
    }

    public Health health() {
        int allowedMaxTrainerCount = 2;

        int maxCount = traineeService.getAll().stream()
                .mapToInt(t -> trainerService.getTraineeTrainerCount(t.getUsername()))
                .max().orElse(0);

        if (maxCount > allowedMaxTrainerCount)
            return Health.down()
                    .withDetail("error", "Too many trainers assigned to a single trainee")
                    .withDetail("trainer count max", maxCount)
                    .withDetail("allowed max", allowedMaxTrainerCount)
                    .build();

        return Health.up().build();
    }
}
