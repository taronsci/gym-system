package com.gym.spring_core.repository;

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
            WHERE NOT EXISTS (
                SELECT t
                FROM tr.trainees t
                WHERE t.username = :traineeUsername
                )
                AND tr.isActive = true
            """)
    List<Trainer> findTrainersNotAssignedToTrainee(@Param("traineeUsername") String traineeUsername);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndUserIdNot(String username, Long id);
}
