package com.gym.spring_core.auth;

import com.gym.spring_core.repository.TrainerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TrainerValidator {

    private TrainerRepository trainerRepository;

    public TrainerValidator(TrainerRepository trainerRepository) {
        this.trainerRepository = trainerRepository;
    }

    public void validate(String trainerUsername) {
        log.info("Validating Trainer with username = {}", trainerUsername);
        trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainer with username %s not found", trainerUsername)));
    }
}
