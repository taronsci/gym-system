package com.gym.gym_service.feign;

import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.gym_service.config.TrainerFeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        name = "trainer-analytics-service",
        configuration = TrainerFeignConfig.class
)
public interface TrainerAnalyticsClient {
    @GetMapping("/trainers/training-summary/{username}")
    List<TrainingMonthlyDurationResponse> getTrainerHoursSummary(@PathVariable String username);
}
