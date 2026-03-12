package com.gym_component_test.util;

import com.gym.gym_service.model.Training;
import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ScenarioScope
public class SummaryScenarioContext {
    private final List<Training> trainings = new ArrayList<>();
    private String traineeUsername;

    public void addTraining(Training t) {
        trainings.add(t);
    }

    public List<Training> getTrainings() {
        return trainings;
    }

    public void setTraineeAuth(String traineeUsername){
        this.traineeUsername = traineeUsername;
    }

    public String getTraineeUsername(){
        return traineeUsername;
    }
}
