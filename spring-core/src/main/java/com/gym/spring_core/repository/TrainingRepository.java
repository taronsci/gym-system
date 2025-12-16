package com.gym.spring_core.repository;

import com.gym.spring_core.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface TrainingRepository extends JpaRepository<Training, Long> {
    int countByTrainingDateAfter(LocalDateTime dateTime);
}
