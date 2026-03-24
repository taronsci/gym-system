package com.gym.gym_service.repository;

import com.gym.gym_service.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface TrainingRepository extends JpaRepository<Training, Long> {
    int countByTrainingDateAfter(LocalDateTime dateTime);

    Optional<Training> findByUuid(UUID uuid);

    @Query(value = """
            SELECT COUNT(*)
            FROM training t
            WHERE t.trainee_id = :traineeId
            AND t.training_date < :end
            AND (t.training_date + t.training_duration * INTERVAL '1 minute') > :start
            """, nativeQuery = true)
    int countOverlappingTrainingsForTrainee(long traineeId, LocalDateTime start, LocalDateTime end);
}
