package com.gym.gym_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.activemq")
public record SpringActiveMqProperties(String brokerUrl) {
}
