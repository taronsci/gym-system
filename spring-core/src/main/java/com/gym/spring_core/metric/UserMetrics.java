package com.gym.spring_core.metric;

import com.gym.spring_core.service.TrainingService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;


@Component
public class UserMetrics {

    private TrainingService trainingService;

    public UserMetrics(MeterRegistry meterRegistry,
                       TrainingService trainingService){
        this.trainingService = trainingService;

        Gauge.builder("upcoming_trainings", this::getUpcomingTrainingsCount)
                .description("Number of upcoming trainings")
                .register(meterRegistry);
    }

    public int getUpcomingTrainingsCount(){
        return trainingService.getTrainingsAfterCount(LocalDateTime.now());
    }
}
