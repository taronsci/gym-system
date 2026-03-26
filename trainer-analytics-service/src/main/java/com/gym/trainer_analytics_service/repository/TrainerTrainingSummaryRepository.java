package com.gym.trainer_analytics_service.repository;

import com.gym.trainer_analytics_service.model.TrainerTrainingSummary;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TrainerTrainingSummaryRepository extends MongoRepository<TrainerTrainingSummary, String>{
    Optional<TrainerTrainingSummary> findByTrainerUsername(String username);
}
