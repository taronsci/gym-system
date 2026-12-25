package com.gym.gym_service.repository;

import com.gym.gym_service.model.Trainee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TraineeRepository extends JpaRepository<Trainee, Long> {
    Optional<Trainee> findByUsername(String username);

    int deleteByUsername(String username);

    boolean existsByUsername(String username);
}
