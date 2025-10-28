package com.gym.spring_core.config;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ComponentScan(basePackages = "com.gym.spring_core")
@PropertySource("classpath:application.properties")
public class ApplicationConfig {

    @Bean
    public Map<String, Trainer> trainerStorage(){
        return new HashMap<>();
    }

    @Bean
    public Map<String, Trainee> traineeStorage(){
        return new HashMap<>();
    }

    @Bean
    public Map<String, Training> trainingStorage(){
        return new HashMap<>();
    }

}
