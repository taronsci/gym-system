package com.gym.spring_core.repository;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TrainingRepository extends JpaRepository<Training, Long> {
    int countByTrainingDateAfter(LocalDateTime dateTime);

    Optional<Training> findByTraineeAndTrainerAndTrainingDate(
            Trainee trainee,
            Trainer trainer,
            LocalDateTime date);
}
