package com.gym.gym_service.service;

import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.gym_service.eureka.TrainerAnalyticsClient;
import com.gym.gym_service.exception.ExternalServiceUnavailableException;
import com.gym.gym_service.exception.InvalidCredentialsException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

@Slf4j
@Service
public class TrainerAnalyticsMicroserviceClient {

    private final TrainerAnalyticsClient client;
    public final String SERVICE_UNAVAILABLE = "Service {trainer-analytics-service} is not available";

    public TrainerAnalyticsMicroserviceClient(TrainerAnalyticsClient client) {
        this.client = client;
    }

    @RateLimiter(name = "trainerAnalyticsService")
    @Bulkhead(name = "trainerAnalyticsService", type = Bulkhead.Type.THREADPOOL)
    @CircuitBreaker(name = "trainerAnalyticsServiceCB", fallbackMethod = "fallbackAddHours")
    public void addTrainerHours(TrainerHoursAddRequest request) {
        log.info("Calling microservice 'trainer-analytics-service' to add training hours {}", request);
        client.addTrainingHours(request);
    }

    @RateLimiter(name = "trainerAnalyticsService")
    @Bulkhead(name = "trainerAnalyticsService", type = Bulkhead.Type.THREADPOOL)
    @CircuitBreaker(name = "trainerAnalyticsServiceCB", fallbackMethod = "fallbackDeleteHours")
    public void deleteTrainerHours(TrainerHoursDeleteRequest request) {
        log.info("Calling microservice 'trainer-analytics-service' to delete training hours {}", request);
        client.deleteTrainingHours(request);
    }

    @RateLimiter(name = "trainerAnalyticsService")
    @Bulkhead(name = "trainerAnalyticsService", type = Bulkhead.Type.THREADPOOL)
    @CircuitBreaker(name = "trainerAnalyticsServiceCB", fallbackMethod = "fallbackGetHours")
    @Retry(name = "trainerAnalyticsServiceRetry")
    public List<TrainingMonthlyDurationResponse> getTrainerHours(String username) {
        log.info("Calling microservice 'trainer-analytics-service' to get training hours for trainer{}", username);
        return client.getTrainerHoursSummary(username);
    }

    public void fallbackAddHours(TrainerHoursAddRequest request, InvalidCredentialsException t) {
        log.warn("Fallback method: InvalidCredentialsException, trainer {}. Action: ADD", request.trainerUsername());
        throw new InvalidCredentialsException(t.getMessage());
    }

    public void fallbackAddHours(TrainerHoursAddRequest request, Throwable t) {
        log.warn("Fallback method: ExternalServiceUnavailable, trainer {}. Action: ADD", request.trainerUsername());
        throw new ExternalServiceUnavailableException(SERVICE_UNAVAILABLE, t);
    }

    public void fallbackDeleteHours(TrainerHoursDeleteRequest request, EntityNotFoundException t) {
        log.warn("Fallback method: Feign NOT FOUND, trainer {}. Action: DELETE, request={}", request.trainerUsername(), request);
        throw t;
    }

    public void fallbackDeleteHours(TrainerHoursDeleteRequest request, Throwable t) {
        log.warn("Fallback method: ExternalServiceUnavailable, trainer {}. Action: DELETE", request.trainerUsername());
        throw new ExternalServiceUnavailableException(SERVICE_UNAVAILABLE, t);
    }

    public List<TrainingMonthlyDurationResponse> fallbackGetHours(String username, EntityNotFoundException t) {
        log.warn("Fallback method: Feign NOT FOUND for trainer {}. Action: GET", username);
        throw t;
    }

    public List<TrainingMonthlyDurationResponse> fallbackGetHours(String username, Throwable t) {
        log.warn("Fallback method: ExternalServiceUnavailable, trainer {}. Action: GET", username);
        throw new ExternalServiceUnavailableException(SERVICE_UNAVAILABLE, t);
    }
}
