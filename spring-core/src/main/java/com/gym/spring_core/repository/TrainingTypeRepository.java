package com.gym.spring_core.repository;

import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.model.TrainingType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainingTypeRepository extends JpaRepository<TrainingType, Long> {
    Optional<TrainingType> findByTrainingName(Specialization trainingName);
}
