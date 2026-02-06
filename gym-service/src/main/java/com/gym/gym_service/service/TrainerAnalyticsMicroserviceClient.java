package com.gym.gym_service.service;

import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.gym_service.eureka.TrainerAnalyticsClient;
import com.gym.gym_service.exception.ExternalServiceUnavailableException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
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

    @CircuitBreaker(name = "trainerAnalyticsServiceCB", fallbackMethod = "fallbackAddHours")
    public void addTrainerHours(TrainerHoursRequest request) {
        log.info("Calling microservice 'trainer-analytics-service' to add training hours {}", request);
        client.addTrainingHours(request);
    }

    @CircuitBreaker(name = "trainerAnalyticsServiceCB", fallbackMethod = "fallbackDeleteHours")
    public void deleteTrainerHours(TrainerHoursDeleteRequest request) {
        log.info("Calling microservice 'trainer-analytics-service' to delete training hours {}", request);
        client.deleteTrainingHours(request);
    }

    @CircuitBreaker(name = "trainerAnalyticsServiceCB", fallbackMethod = "fallbackGetHours")
    @Retry(name = "trainerAnalyticsServiceRetry")
    public List<TrainingMonthlyDurationResponse> getTrainerHours(String username) {
        log.info("Calling microservice 'trainer-analytics-service' to get training hours for trainer{}", username);
        return client.getTrainerHoursSummary(username);
    }

    public void fallbackAddHours(TrainerHoursRequest request, Throwable t) {
        log.warn("Fallback method: ExternalServiceUnavailable, trainer {}. Action: ADD", request.trainerUsername());
        throw new ExternalServiceUnavailableException("Failed Add", t);
    }

    public void fallbackDeleteHours(TrainerHoursDeleteRequest request, FeignException.NotFound t) {
        log.warn("Fallback method: Feign NOT FOUND, trainer {}. Action: DELETE, request={}", request.trainerUsername(), request);
        throw t;
    }

    public void fallbackDeleteHours(TrainerHoursDeleteRequest request, Throwable t) {
        log.warn("Fallback method: ExternalServiceUnavailable, trainer {}. Action: DELETE", request.trainerUsername());
        throw new ExternalServiceUnavailableException("Failed Delete", t);
    }

    public List<TrainingMonthlyDurationResponse> fallbackGetHours(String username, FeignException.NotFound t) {
        log.warn("Fallback method: Feign NOT FOUND for trainer {}. Action: GET", username);
        throw t;
    }

    public List<TrainingMonthlyDurationResponse> fallbackGetHours(String username, Throwable t) throws Throwable {
        log.warn("Fallback method: ExternalServiceUnavailable, trainer {}. Action: GET", username);
        throw new ExternalServiceUnavailableException("Failed Get", t);
    }
}
