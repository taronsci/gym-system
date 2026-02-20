package com.gym.gym_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jms.redelivery")
public record JmsProperties(
        int maximumRedeliveries,
        long initialDelay,
        double backoffMultiplier
) {
}

