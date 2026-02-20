package com.gym.gym_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;

@Slf4j
public class TrainerFeignConfig {
    @Bean
    public RequestInterceptor apiKeyInterceptor(TrainerServiceProperties props) {
        return requestTemplate -> {
            requestTemplate.header("X-API-KEY", props.apiKey());
            log.debug("Added X-API-KEY header to outgoing Feign request to {}", requestTemplate.url());
        };
    }

    @Bean
    public ErrorDecoder errorDecoder(ObjectMapper objectMapper){
        return new FeignErrorDecoder(objectMapper);
    }
}
