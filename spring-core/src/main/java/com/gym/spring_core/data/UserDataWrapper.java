package com.gym.spring_core.data;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.model.TrainingType;
import lombok.Data;

import java.util.List;

@Data
public class UserDataWrapper {
    private List<Trainer> trainers;
    private List<Trainee> trainees;
    private List<Training> trainings;
    private List<TrainingType> trainingTypes;
}
