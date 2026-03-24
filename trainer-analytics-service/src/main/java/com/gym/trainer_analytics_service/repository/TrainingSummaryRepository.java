package com.gym.trainer_analytics_service.repository;

import com.gym.trainer_analytics_service.model.Trainer;
import com.gym.trainer_analytics_service.model.TrainingSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainingSummaryRepository extends JpaRepository<TrainingSummary, Long> {
    List<TrainingSummary> findByTrainer(Trainer trainer);

    @Modifying
    @Transactional
    @Query("""
            UPDATE TrainingSummary th
            SET th.minutes = th.minutes + :minutes
            WHERE th.trainer = :trainer AND th.year = :year AND th.month = :month
            """)
    int addMinutesToExistingTrainer(Trainer trainer, int year, int month, double minutes);

    Optional<TrainingSummary> findByTrainerAndYearAndMonth(Trainer trainer, int year, int month);
}
