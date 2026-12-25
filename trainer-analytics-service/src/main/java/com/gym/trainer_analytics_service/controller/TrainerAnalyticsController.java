package com.gym.trainer_analytics_service.controller;

import com.gym.dto.YearDataResponse;
import com.gym.trainer_analytics_service.service.TrainerAnalyticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Validated
@RequestMapping("/trainers/training-summary")
public class TrainerAnalyticsController {
    private TrainerAnalyticsService trainerAnalyticsService;

    public TrainerAnalyticsController(TrainerAnalyticsService trainerAnalyticsService) {
        this.trainerAnalyticsService = trainerAnalyticsService;
    }

    @GetMapping("/{username}")
    public List<YearDataResponse> getTraineeProfile(@PathVariable String username) {
        log.info("Incoming request: GET /trainers/training-summary/{}", username);
        List<YearDataResponse> resp = trainerAnalyticsService.getTrainerSummary(username);
        log.info("Response: 200 OK – retrieved trainer summary={}", username);
        return resp;
    }
}
