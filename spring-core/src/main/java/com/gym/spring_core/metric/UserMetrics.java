package com.gym.spring_core.metric;

import com.gym.spring_core.repository.TrainingRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;


@Component
public class UserMetrics {

    private Counter failedValidationCounter;
    private TrainingRepository trainingRepository;

    public UserMetrics(MeterRegistry meterRegistry,
                       TrainingRepository trainingRepository){
        this.trainingRepository = trainingRepository;

        this.failedValidationCounter = Counter.builder("failed_login_attempts_total")
                .description("total number of failed login attempts")
                .register(meterRegistry);

        Gauge.builder("upcoming_trainings", this::getUpcomingTrainingsCount)
                .description("Number of upcoming trainings")
                .register(meterRegistry);
    }

    public void incrementFailedValidationCounter(){
        failedValidationCounter.increment();
    }

    public int getUpcomingTrainingsCount(){
        return trainingRepository.countByTrainingDateAfter(LocalDateTime.now());
    }
}
