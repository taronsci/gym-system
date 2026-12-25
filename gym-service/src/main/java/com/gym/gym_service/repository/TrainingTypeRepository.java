package com.gym.gym_service.repository;

import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.model.TrainingType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainingTypeRepository extends JpaRepository<TrainingType, Long> {
    Optional<TrainingType> findByTrainingName(Specialization trainingName);
}
