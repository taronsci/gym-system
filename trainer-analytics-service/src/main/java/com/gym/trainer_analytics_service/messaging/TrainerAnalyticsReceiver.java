package com.gym.trainer_analytics_service.messaging;

import com.gym.dto.*;
import com.gym.trainer_analytics_service.aop.AddTransactionId;
import com.gym.trainer_analytics_service.service.TrainerAnalyticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

import java.lang.IllegalStateException;


@Slf4j
@Service
public class TrainerAnalyticsReceiver {

    private final TrainerAnalyticsService trainerAnalyticsService;

    public TrainerAnalyticsReceiver(TrainerAnalyticsService trainerAnalyticsService) {
        this.trainerAnalyticsService = trainerAnalyticsService;
    }

    @JmsListener(destination = "${activemq.trainer.analytics.queue}")
    @AddTransactionId
    public void receiveMessage(Message<?> message) {
        log.info("Incoming message: {}", message);

        Object payload = message.getPayload();

        if (payload instanceof TrainerHoursAddRequest addRequest) {
            trainerAnalyticsService.addTrainerSummary(addRequest);
            log.info("Processed message: trainer hours added");

        } else if (payload instanceof TrainerHoursDeleteRequest deleteRequest) {
            try {
                trainerAnalyticsService.deleteTrainerSummary(deleteRequest);
                log.info("Processed message: trainer hours deleted");
            } catch (IllegalStateException e) {
                log.info("Processed message: Illegal state");
                throw e;
            }

        } else {
            log.warn("Unknown message type: {}", payload.getClass());
        }
    }
}
