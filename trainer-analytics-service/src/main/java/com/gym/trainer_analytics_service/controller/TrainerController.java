package com.gym.trainer_analytics_service.controller;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_analytics_service.service.TrainerService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void registerTrainerHours(@Valid @RequestBody TrainerHoursAddRequest trainerHoursAddRequest) {
        log.info("Incoming request: POST /trainers/training-summary");
        trainerService.addTrainerSummary(trainerHoursAddRequest);
        log.info("Response: 201 CREATED - trainer hours added");
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrainerHours(@Valid @RequestBody TrainerHoursDeleteRequest trainerHoursDeleteRequest) {
        log.info("Incoming request: DELETE /trainers/training-summary");
        trainerService.deleteTrainerSummary(trainerHoursDeleteRequest);
        log.info("Response: 204 NO CONTENT - trainer hours deleted");
    }

    @GetMapping("/{username}")
    public List<TrainingMonthlyDurationResponse> getTraineeProfile(@PathVariable String username) {
        log.info("Incoming request: GET /trainers/training-summary/{}", username);
        List<TrainingMonthlyDurationResponse> resp = trainerService.getTrainerSummary(username);
        log.info("Response: 200 OK – retrieved trainer summary={}", username);
        return resp;
    }
}
