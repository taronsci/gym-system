package com.gym.trainer_analytics_service.controller;

import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_analytics_service.service.TrainerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Validated
@RequestMapping("/trainers/training-summary")
public class TrainerController {
    private TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @GetMapping("/{username}")
    public List<TrainingMonthlyDurationResponse> getTraineeProfile(@PathVariable String username) {
        log.info("Incoming request: GET /trainers/training-summary/{}", username);
        List<TrainingMonthlyDurationResponse> resp = trainerService.getTrainerSummary(username);
        log.info("Response: 200 OK – retrieved trainer summary={}", username);
        return resp;
    }
}
