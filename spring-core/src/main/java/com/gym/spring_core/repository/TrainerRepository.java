package com.gym.spring_core.repository;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    Optional<Trainer> findByUsername(String username);

    @Query("""
            SELECT tr FROM Trainer tr
            WHERE :trainee NOT MEMBER OF tr.trainees
            AND tr.isActive = true
            """)
    List<Trainer> findTrainersNotAssignedToTrainee(@Param("trainee") Trainee trainee);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndUserIdNot(String username, Long id);

    @Query("SELECT COUNT(t) FROM Trainer t JOIN t.trainees tr WHERE tr.username = :traineeUsername")
    int countByTraineeUsername(@Param("traineeUsername") String traineeUsername);

    @Query("SELECT COUNT(DISTINCT t.trainingType) FROM Trainer t")
    int countDistinctTrainingTypes();
}
