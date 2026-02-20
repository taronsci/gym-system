package com.gym.gym_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "activemq.queue.trainer.analytics")
public record ActiveMqProperties(String queue) {
}
