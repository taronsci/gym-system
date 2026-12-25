package com.gym.gym_service.messaging;


import com.gym.dto.*;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.gym_service.config.ActiveMqProperties;
import com.gym.gym_service.exception.ExternalServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TrainerAnalyticsSender {
    private final JmsTemplate jmsTemplate;
    private final TransactionIdPostProcessor tIdPostProcessor;

    private final ActiveMqProperties activeMqProperties;

    public TrainerAnalyticsSender(JmsTemplate jmsTemplate,
                                  TransactionIdPostProcessor tIdPostProcessor,
                                  ActiveMqProperties activeMqProperties) {
        this.jmsTemplate = jmsTemplate;
        this.tIdPostProcessor = tIdPostProcessor;
        this.activeMqProperties = activeMqProperties;
    }

    public void sendTrainerHours(TrainerHoursAddRequest request) {
        log.info("Sending message to add trainer hours: {}", request);
        try {
            jmsTemplate.convertAndSend(activeMqProperties.queue(), request, tIdPostProcessor);
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException("Failed to communicate with Trainer Analytics Service", e);
        }
    }

    public void sendDeleteTrainerHours(TrainerHoursDeleteRequest request) {
        log.info("Sending message to delete trainer hours: {}", request);
        try {
            jmsTemplate.convertAndSend(activeMqProperties.queue(), request, tIdPostProcessor);
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException("Failed to communicate with Trainer Analytics Service", e);
        }
    }
}
