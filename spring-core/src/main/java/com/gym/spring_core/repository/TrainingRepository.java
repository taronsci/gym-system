package com.gym.spring_core.repository;

import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TrainingRepository extends JpaRepository<Training, Long> {
    @Query("""
             SELECT t FROM Training t
             WHERE t.trainee.username = :username
             AND (:fromDate IS NULL OR t.trainingDate >= :fromDate)
             AND (:toDate IS NULL OR t.trainingDate <= :toDate)
             AND (:trainerName IS NULL OR t.trainer.firstName = :trainerName)
             AND (:trainingTypeName IS NULL OR t.trainingType.trainingName = :trainingTypeName)
            """)
    List<Training> findTraineeTrainings(
            @Param("username") String username,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("trainerName") String trainerName,
            @Param("trainingTypeName") Specialization trainingTypeName
    );

    @Query("""
             SELECT t FROM Training t
             WHERE t.trainer.username = :username
             AND (:fromDate IS NULL OR t.trainingDate >= :fromDate)
             AND (:toDate IS NULL OR t.trainingDate <= :toDate)
             AND (:traineeName IS NULL OR t.trainee.firstName = :traineeName)
            """)
    List<Training> findTrainerTrainings(
            @Param("username") String username,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("traineeName") String traineeName
    );

    int countByTrainingDateAfter(LocalDateTime dateTime);

    List<Training> findByTraineeUsernameAndTrainingDateBetweenAndTrainerFirstNameAndTrainingTypeTrainingName(
            String traineeUsername,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            String trainerName,
            Specialization trainingTypeName
    );
}
