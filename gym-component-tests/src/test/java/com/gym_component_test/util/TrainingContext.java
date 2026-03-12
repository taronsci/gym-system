package com.gym_component_test.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TrainingContext {
    private UUID trainingUuid;

    public UUID getTrainingUuid() {
        return trainingUuid;
    }

    public void setTrainingUuid(UUID trainingUuid) {
        this.trainingUuid = trainingUuid;
    }
}
