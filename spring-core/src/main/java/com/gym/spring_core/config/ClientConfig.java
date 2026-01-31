package com.gym.spring_core.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@EnableConfigurationProperties(TrainerServiceProperties.class)
@Configuration
public class ClientConfig {
}
