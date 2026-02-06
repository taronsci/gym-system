package com.gym.gym_service.repository;

import com.gym.gym_service.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface TrainingRepository extends JpaRepository<Training, Long> {
    int countByTrainingDateAfter(LocalDateTime dateTime);

    Optional<Training> findByUuid(UUID uuid);
}
