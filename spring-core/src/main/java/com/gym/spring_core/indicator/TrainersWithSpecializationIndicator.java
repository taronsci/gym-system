package com.gym.spring_core.indicator;

import com.gym.spring_core.service.TrainerService;
import com.gym.spring_core.service.TrainingService;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class TrainersWithSpecializationIndicator implements HealthIndicator {

    private TrainerService trainerService;
    private TrainingService trainingService;

    public TrainersWithSpecializationIndicator(TrainerService trainerService,
                                               TrainingService trainingService) {
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public Health health() {
        int totalTypes = trainingService.getTrainingTypeCount();
        int currentTypeCount = trainerService.getUniqueTrainerTrainingTypeCount();

        if (totalTypes != currentTypeCount)
            return Health.down()
                    .withDetail("error", "There must be at least 1 trainer for each training type")
                    .withDetail("total types", totalTypes)
                    .withDetail("current types", currentTypeCount)
                    .build();

        return Health.up().build();
    }
}
