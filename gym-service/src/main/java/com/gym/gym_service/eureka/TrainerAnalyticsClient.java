package com.gym.gym_service.eureka;

import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.gym_service.config.TrainerFeignConfig;
import com.gym.dto.TrainingMonthlyDurationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(
        name = "trainer-analytics-service",
        configuration = TrainerFeignConfig.class
)
public interface TrainerAnalyticsClient {

    @PostMapping("/trainers/training-summary")
    void addTrainingHours(@RequestBody TrainerHoursAddRequest trainerHoursAddRequest);

    @DeleteMapping("/trainers/training-summary")
    void deleteTrainingHours(@RequestBody TrainerHoursDeleteRequest trainerHoursRequest);

    @GetMapping("/trainers/training-summary/{username}")
    List<TrainingMonthlyDurationResponse> getTrainerHoursSummary(@PathVariable String username);
}
