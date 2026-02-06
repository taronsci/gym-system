package com.gym.trainer_analytics_service.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.api-key")
public record ApiKeyProperties(String header, String value) {
}

