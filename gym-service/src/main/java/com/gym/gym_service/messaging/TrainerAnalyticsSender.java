package com.gym.gym_service.messaging;


import com.gym.dto.*;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.gym_service.exception.ExternalServiceUnavailableException;
import jakarta.jms.Message;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class TrainerAnalyticsSender {
    private final JmsTemplate jmsTemplate;
    private final TransactionIdPostProcessor tIdPostProcessor;

    private final String addHoursQueue;
    private final String deleteHoursQueue;
    private final String summaryQueryQueue;

    public TrainerAnalyticsSender(JmsTemplate jmsTemplate,
                                  TransactionIdPostProcessor tIdPostProcessor,
                                  @Value("${activemq.queue.trainer.analytics.add}") String addHoursQueue,
                                  @Value("${activemq.queue.trainer.analytics.delete}") String deleteHoursQueue,
                                  @Value("${activemq.queue.trainer.analytics.summary}") String summaryQueryQueue) {
        this.jmsTemplate = jmsTemplate;
        this.tIdPostProcessor = tIdPostProcessor;
        this.addHoursQueue = addHoursQueue;
        this.deleteHoursQueue = deleteHoursQueue;
        this.summaryQueryQueue = summaryQueryQueue;
    }

    public void sendTrainerHours(TrainerHoursAddRequest request) {
        log.info("Sending message to add trainer hours: {}", request);
        try {
            jmsTemplate.convertAndSend(addHoursQueue, request, tIdPostProcessor);
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException("Failed to communicate with Trainer Analytics Service", e);
        }
    }

    public void sendDeleteTrainerHours(TrainerHoursDeleteRequest request) {
        log.info("Sending message to delete trainer hours: {}", request);
        try {
            jmsTemplate.convertAndSend(deleteHoursQueue, request, tIdPostProcessor);
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException("Failed to communicate with Trainer Analytics Service", e);
        }
    }

    public List<TrainingMonthlyDurationResponse> sendTrainerHoursQuery(TrainerHoursRequest request) {
        log.info("Sending sync query for trainer hours for username: {}", request.trainerUsername());

        TrainerAnalyticsResponse data;
        try {
            Message reply = jmsTemplate.sendAndReceive(summaryQueryQueue, session -> {
                Message msg = jmsTemplate.getMessageConverter().toMessage(request, session);
                msg.setStringProperty("transactionId", MDC.get("transactionId"));
                return msg;
            });
            log.info("Received reply for {}, from Trainer service. Reply={}", request.trainerUsername(), reply);

            Optional.ofNullable(reply).orElseThrow(() ->
                    new ExternalServiceUnavailableException("No reply received from Trainer Analytics Service"));

            data = (TrainerAnalyticsResponse) jmsTemplate.getMessageConverter().fromMessage(reply);
            log.info("Received TrainerAnalyticsResponse={}, from Trainer service.", data);

        } catch (ExternalServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException("Failed to communicate with Trainer Analytics Service", e);
        }

        if (data.success()) {
            log.info("Received list of size {}, {}", data.payload().size(), data);
            return data.payload();
        } else {
            log.info("Trainer analytics service returned error: {} - {}", data.errorCode(), data.errorMessage());
            return Collections.emptyList();
        }
    }

}
