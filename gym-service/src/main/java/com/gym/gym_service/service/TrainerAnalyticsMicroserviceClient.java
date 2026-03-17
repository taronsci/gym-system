package com.gym.gym_service.service;


import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.dto.YearDataResponse;
import com.gym.gym_service.feign.TrainerAnalyticsClient;
import com.gym.gym_service.exception.ExternalServiceUnavailableException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class TrainerAnalyticsMicroserviceClient {

    private final TrainerAnalyticsClient client;

    public TrainerAnalyticsMicroserviceClient(TrainerAnalyticsClient client) {
        this.client = client;
    }

    @RateLimiter(name = "trainerAnalyticsService")
    @Bulkhead(name = "trainerAnalyticsService", type = Bulkhead.Type.THREADPOOL)
    @CircuitBreaker(name = "trainerAnalyticsServiceCB", fallbackMethod = "fallbackGetHours")
    @Retry(name = "trainerAnalyticsServiceRetry")
    public List<YearDataResponse> getTrainerHours(String username) {
        log.info("Calling microservice 'trainer-analytics-service' to get training hours for trainer{}", username);
        return client.getTrainerHoursSummary(username);
    }

    public List<TrainingMonthlyDurationResponse> fallbackGetHours(String username, EntityNotFoundException t) {
        log.warn("Fallback method: Feign NOT FOUND for trainer {}. Action: GET", username);
        throw t;
    }

    public List<TrainingMonthlyDurationResponse> fallbackGetHours(String username, Throwable t) {
        log.warn("Fallback method: ExternalServiceUnavailable, trainer {}. Action: GET", username);
        throw new ExternalServiceUnavailableException("Service {trainer-analytics-service} is not available", t);
    }

}
