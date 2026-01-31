package com.gym.spring_core.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

public class TrainerFeignConfig {
    @Bean
    public RequestInterceptor apiKeyInterceptor(TrainerServiceProperties props) {
        System.out.println("Trainer API key = " + props.apiKey());
        return requestTemplate -> requestTemplate.header("X-API-KEY", props.apiKey());
    }
}
