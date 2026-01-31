package com.gym.spring_core.service;

import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.spring_core.eureka.TrainerClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class TrainerMicroserviceClient {

    private final TrainerClient client;

    public TrainerMicroserviceClient(TrainerClient client) {
        this.client = client;
    }

    @CircuitBreaker(name = "trainerServiceCB", fallbackMethod = "fallbackAddHours")
    public void addTrainerHours(TrainerHoursRequest request) {
        log.info("Calling microservice 'trainerService' to add training hours {}", request);
        client.addTrainingHours(request);
    }

    @CircuitBreaker(name = "trainerServiceCB", fallbackMethod = "fallbackDeleteHours")
    public void deleteTrainerHours(TrainerHoursRequest request) {
        log.info("Calling microservice 'trainerService' to delete training hours {}", request);
        client.deleteTrainingHours(request);
    }

    @CircuitBreaker(name = "trainerServiceCB", fallbackMethod = "fallbackGetHours")
    public List<TrainingMonthlyDurationResponse> getTrainerHours(String username) {
        log.info("Calling microservice 'trainerService' to get training hours for trainer{}", username);
        return client.getTrainerHoursSummary(username);
    }

    public void fallbackAddHours(TrainerHoursRequest request, Throwable t) {
        fallback(request, t, "ADD");
    }

    public void fallbackDeleteHours(TrainerHoursRequest request, Throwable t) {
        fallback(request, t, "DELETE");
    }

    public void fallbackGetHours(TrainerHoursRequest request, Throwable t) {
        fallback(request, t, "GET");
    }

    private void fallback(TrainerHoursRequest request, Throwable t, String action) {
        log.warn("Trainer service unavailable for {}. Action: {}", request.trainerUsername(), action);
    }
}
