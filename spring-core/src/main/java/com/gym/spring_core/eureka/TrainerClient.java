package com.gym.spring_core.eureka;

import com.gym.dto.TrainerHoursRequest;
import com.gym.spring_core.config.TrainerFeignConfig;
import com.gym.dto.TrainingMonthlyDurationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(
        name = "trainer-service",
        configuration = TrainerFeignConfig.class
)
public interface TrainerClient {

    @PostMapping("/trainers/training-summary")
    void addTrainingHours(@RequestBody TrainerHoursRequest trainerHoursRequest);

    @DeleteMapping("/trainers/training-summary")
    void deleteTrainingHours(@RequestBody TrainerHoursRequest trainerHoursRequest);

    @GetMapping("/trainers/training-summary/{username}")
    List<TrainingMonthlyDurationResponse> getTrainerHoursSummary(@PathVariable String username);
}
