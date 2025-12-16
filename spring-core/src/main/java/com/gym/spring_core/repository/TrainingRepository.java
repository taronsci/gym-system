package com.gym.spring_core.repository;

import com.gym.spring_core.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingRepository extends JpaRepository<Training, Long> {
}
