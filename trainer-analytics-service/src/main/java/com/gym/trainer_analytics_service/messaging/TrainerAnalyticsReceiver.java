package com.gym.trainer_analytics_service.messaging;

import com.gym.dto.*;
import com.gym.trainer_analytics_service.aop.AddTransactionId;
import com.gym.trainer_analytics_service.service.TrainerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

import java.lang.IllegalStateException;


@Slf4j
@Service
public class TrainerAnalyticsReceiver {

    private final TrainerService trainerService;

    public TrainerAnalyticsReceiver(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @JmsListener(destination = "${activemq.queue.trainer.analytics.queue}")
    @AddTransactionId
    public void receiveAddMessage(Message<TrainerHoursAddRequest> message) {
        log.info("Incoming message: ADD {}", message);
        TrainerHoursAddRequest request = message.getPayload();
        trainerService.addTrainerSummary(request);
        log.info("Processed message: trainer hours added");
    }


    @JmsListener(destination = "${activemq.queue.trainer.analytics.queue}")
    @AddTransactionId
    public void receiveDeleteMessage(Message<TrainerHoursDeleteRequest> message) {
        log.info("Incoming message: DELETE {}", message);
        TrainerHoursDeleteRequest request = message.getPayload();
        try {
            trainerService.deleteTrainerSummary(request);
        } catch (IllegalStateException e) {
            log.info("Processed message: Illegal state");
            throw e;
        }
        log.info("Processed message: trainer hours deleted");
    }
}
