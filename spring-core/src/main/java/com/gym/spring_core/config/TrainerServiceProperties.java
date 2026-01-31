package com.gym.spring_core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "services.trainer")
public record TrainerServiceProperties(String apiKey) {
}
